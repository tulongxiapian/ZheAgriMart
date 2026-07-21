import dayjs from 'dayjs'
import request from '@/utils/request'
import { products, enrichProduct, imageAssets, sellers, traceRecords } from '@/data/products'

const farmerProfileKey = 'zheagri-farmer-profile'
const farmerProductsKey = 'zheagri-farmer-products'

function fileToDataUrl(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(reader.result)
    reader.onerror = reject
    reader.readAsDataURL(file)
  })
}

function readRows(result) {
  const rows = result?.rows || result?.data?.rows || result?.data || result
  return Array.isArray(rows) ? rows : []
}

function normalizeTraceRecord(record) {
  if (!record) {
    return null
  }
  return {
    ...record,
    image: record.image || imageAssets.market,
    nodes: Array.isArray(record.nodes) && record.nodes.length ? record.nodes : [
      { title: '产地采收', desc: `${record.origin || '浙江产地'}完成分级采收` },
      { title: '质量检测', desc: '平台质量检测合格' },
      { title: '入仓发运', desc: `${record.sellerName || '卖家'}完成打包发运` }
    ]
  }
}

function normalizeProductDetail(payload) {
  const source = payload?.product || payload
  const product = enrichProduct(source)
  const certifications = Array.isArray(payload?.certifications) ? payload.certifications : []
  const reviews = Array.isArray(payload?.reviews) ? payload.reviews : []
  const traceBatch = payload?.traceBatch || null
  const trustSummary = payload?.trustSummary || {
    certificationCount: certifications.length,
    reviewCount: reviews.length,
    averageScore: product.rating,
    hasTrace: Boolean(product.traceCode),
    traceCode: product.traceCode,
    tracePath: product.tracePath || (product.traceCode ? `/trace?code=${encodeURIComponent(product.traceCode)}` : ''),
    evidenceLevel: '待完善'
  }

  product.traceCode = product.traceCode || trustSummary.traceCode || traceBatch?.traceCode
  product.tracePath = product.tracePath || trustSummary.tracePath || traceBatch?.tracePath
  product.rating = trustSummary.averageScore || product.rating
  return { product, certifications, reviews, traceBatch, trustSummary }
}

export function buildTraceUrl(traceCode) {
  const query = traceCode ? `?code=${encodeURIComponent(traceCode)}` : ''
  if (typeof window === 'undefined') {
    return `/trace${query}`
  }
  return new URL(`/trace${query}`, window.location.origin).href
}

export async function uploadProductImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  try {
    const result = await request({
      url: '/agri/product/file-resources/upload',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    const url = result?.data?.url || result?.url
    if (url) {
      return { url, mode: 'remote' }
    }
  } catch {}
  return { url: await fileToDataUrl(file), mode: 'local' }
}

export function readLocalFarmerProfile() {
  try {
    return JSON.parse(localStorage.getItem(farmerProfileKey) || 'null')
  } catch {
    return null
  }
}

export function saveLocalFarmerProfile(profile) {
  localStorage.setItem(farmerProfileKey, JSON.stringify(profile))
}

export function readLocalFarmerProducts() {
  try {
    return JSON.parse(localStorage.getItem(farmerProductsKey) || '[]').map(enrichProduct)
  } catch {
    return []
  }
}

function saveLocalFarmerProduct(product) {
  const rows = readLocalFarmerProducts()
  const next = rows.filter((item) => String(item.id) !== String(product.id))
  next.unshift(enrichProduct(product))
  localStorage.setItem(farmerProductsKey, JSON.stringify(next))
}

function mergeProducts(remoteRows) {
  const rows = Array.isArray(remoteRows) && remoteRows.length ? remoteRows.map(enrichProduct) : products
  const localRows = readLocalFarmerProducts()
  const ids = new Set(localRows.map((item) => String(item.id)))
  return [...localRows, ...rows.filter((item) => !ids.has(String(item.id)))]
}

export async function fetchProducts(params = {}) {
  try {
    const result = await request({
      url: '/agri/product/list',
      method: 'get',
      params
    })
    return mergeProducts(readRows(result))
  } catch {}
  return mergeProducts(products)
}

export async function fetchProductDetail(id) {
  const local = readLocalFarmerProducts().find((item) => String(item.id) === String(id))
  if (local) {
    return normalizeProductDetail(local)
  }
  try {
    const result = await request({
      url: '/agri/shop-bff/products/' + id,
      method: 'get'
    })
    const detail = result?.data || result
    if (detail?.product || detail?.id) {
      return normalizeProductDetail(detail)
    }
  } catch {}
  return normalizeProductDetail(products.find((item) => String(item.id) === String(id)))
}

export async function fetchSellers(params = {}) {
  try {
    const result = await request({
      url: '/agri/supplier/list',
      method: 'get',
      params
    })
    const rows = readRows(result)
    if (rows.length) {
      return rows
    }
  } catch {}
  return sellers
}

export async function fetchTraceRecords(params = {}) {
  try {
    const result = await request({
      url: '/agri/trace/list',
      method: 'get',
      params
    })
    const rows = readRows(result)
    if (rows.length) {
      return rows.map(normalizeTraceRecord)
    }
  } catch {}
  return traceRecords.map(normalizeTraceRecord)
}

export async function fetchTraceRecordByCode(traceCode) {
  if (!traceCode) {
    return null
  }
  try {
    const result = await request({
      url: '/agri/trace/code/' + encodeURIComponent(traceCode),
      method: 'get'
    })
    const record = normalizeTraceRecord(result?.data || result)
    if (record && record.traceCode) {
      return record
    }
  } catch {}
  return normalizeTraceRecord(
    traceRecords.find((item) => item.traceCode === traceCode || item.batchNo === traceCode)
  )
}

export async function registerFarmer(payload) {
  try {
    const result = await request({
      url: '/agri/supplier/farmer/register',
      method: 'post',
      data: payload
    })
    const profile = result?.data || result
    if (profile && profile.id) {
      saveLocalFarmerProfile(profile)
    }
    return result
  } catch {
    const profile = {
      id: 'F' + Date.now(),
      supplierName: payload.farmName || `${payload.farmerName || '农户'}的农场`,
      sellerType: '农户',
      roleType: 'FARMER',
      level: '普通',
      auditStatus: '待审核',
      status: '待审核',
      createTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
      ...payload
    }
    saveLocalFarmerProfile(profile)
    return { code: 200, msg: '农户注册成功', data: profile }
  }
}

export async function fetchFarmerProducts(farmerId) {
  try {
    const result = await request({
      url: '/agri/product/farmer/list',
      method: 'get',
      params: { farmerId }
    })
    const rows = readRows(result)
    if (rows.length) {
      return rows.map(enrichProduct)
    }
  } catch {}
  return readLocalFarmerProducts().filter((item) => !farmerId || String(item.farmerId) === String(farmerId))
}

export async function publishFarmerProduct(payload) {
  const product = {
    id: 'FP' + Date.now(),
    sourceType: '农户发布',
    isFarmerProduct: '1',
    auditStatus: '待审核',
    status: '上架',
    unit: '件',
    marketPrice: Number(payload.price || 0) + 20,
    rating: 4.8,
    sold: 0,
    image: payload.image || imageAssets.market,
    tags: payload.tags || ['农户直供', '产地现发'],
    specs: payload.specs || ['农户自主发布', '平台待审核', '支持产地直发'],
    traceCode: 'TR-FARM-' + dayjs().format('YYYYMMDDHHmmss'),
    createTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
    ...payload
  }
  try {
    const result = await request({
      url: '/agri/product/farmer/publish',
      method: 'post',
      data: product
    })
    const data = enrichProduct(result?.data || product)
    saveLocalFarmerProduct(data)
    return { code: 200, msg: result?.msg || '农产品发布成功', data }
  } catch {
    saveLocalFarmerProduct(product)
    return { code: 200, msg: '农产品已保存', data: product }
  }
}


function buildLocalShopUser(payload) {
  const account = payload.account || payload.username || payload.phone || payload.nickname || 'shop-user'
  return {
    id: 'U' + Date.now(),
    userName: account,
    nickname: payload.nickname || account,
    phone: payload.phone || (/^1[3-9]\d{9}$/.test(account) ? account : ''),
    roleType: 'CONSUMER',
    token: 'local-shop-token-' + Date.now()
  }
}

function normalizeShopUser(payload, fallback) {
  const data = payload?.data || payload || {}
  const user = data.user || data.userInfo || data.sysUser || {}
  const token = data.access_token || data.accessToken || data.token || payload?.token || fallback?.token
  return {
    id: user.userId || user.id || data.userId || data.id || fallback.id,
    userName: user.userName || data.userName || fallback.userName,
    nickname: user.nickName || user.nickname || data.nickName || data.nickname || fallback.nickname,
    phone: user.phonenumber || user.phone || data.phone || fallback.phone,
    roleType: 'CONSUMER',
    token
  }
}

export async function loginShopUser(payload) {
  const fallback = buildLocalShopUser(payload)
  try {
    const result = await request({
      url: '/auth/login',
      method: 'post',
      data: {
        username: payload.account || payload.username || payload.phone,
        password: payload.password
      }
    })
    return normalizeShopUser(result, fallback)
  } catch {}
  return fallback
}

export async function registerShopUser(payload) {
  const fallback = buildLocalShopUser(payload)
  try {
    const result = await request({
      url: '/auth/register',
      method: 'post',
      data: {
        username: payload.phone || payload.nickname,
        password: payload.password,
        nickName: payload.nickname,
        phonenumber: payload.phone
      }
    })
    return normalizeShopUser(result, fallback)
  } catch {}
  return fallback
}

export async function submitOrder(payload) {
  try {
    return await request({
      url: '/agri/order',
      method: 'post',
      data: payload
    })
  } catch {
    const order = {
      id: Date.now(),
      orderNo: 'ZA' + dayjs().format('YYYYMMDDHHmmss'),
      payStatus: '待支付',
      orderStatus: '待发货',
      createTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
      ...payload
    }
    const orders = JSON.parse(localStorage.getItem('zheagri-shop-orders') || '[]')
    orders.unshift(order)
    localStorage.setItem('zheagri-shop-orders', JSON.stringify(orders))
    return { code: 200, msg: '订单已保存', data: order }
  }
}
