import dayjs from 'dayjs'
import request from '@/utils/request'
import { imageAssets } from '@/data/products'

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

function apiBasePrefix() {
  const base = String(import.meta.env.VITE_APP_BASE_API || '').trim()
  if (!base || base === '/') return ''
  return base.replace(/\/$/, '')
}

function displayImageUrl(url) {
  const text = String(url || '').trim()
  if (!text) return ''
  if (/^(https?:)?\/\//i.test(text) || text.startsWith('data:') || text.startsWith('blob:')) return text
  if (text.startsWith('/dev-api/')) return text
  if (text.startsWith('/agri/')) return apiBasePrefix() + text
  return text
}

function readRows(result) {
  const rows = result?.rows || result?.data?.rows || result?.data || result
  return Array.isArray(rows) ? rows : []
}

function readData(result, fallback = {}) {
  const data = result?.data || result
  return data && typeof data === 'object' && !Array.isArray(data) ? data : fallback
}

function toNumber(value, fallback = 0) {
  const number = Number(value)
  return Number.isFinite(number) ? number : fallback
}

function toArray(value) {
  if (Array.isArray(value)) return value.filter(Boolean)
  if (typeof value === 'string' && value.trim()) {
    return value.split(/[、，,|]/).map((item) => item.trim()).filter(Boolean)
  }
  return []
}

function normalizeProduct(record = {}) {
  const id = record.id ?? record.productId
  const price = toNumber(record.price ?? record.minPrice)
  const marketPrice = toNumber(record.marketPrice ?? record.maxPrice, price)
  const tags = toArray(record.tags)
  const subtitleTags = toArray(record.subtitle)
  const specs = toArray(record.specs)
  const skuName = record.skuName || record.sku_name
  const unit = record.unit || '份'

  return {
    ...record,
    id,
    productName: record.productName || record.product_name || '',
    shortName: record.shortName || record.productName || record.product_name || '',
    image: displayImageUrl(record.image || record.mainImage || record.main_image),
    origin: record.origin || [record.originCity, record.originDistrict].filter(Boolean).join('') || record.originDetail || '',
    sellerName: record.sellerName || record.shopName || record.supplierName || '',
    category: record.category || record.categoryName || '未分类',
    price,
    marketPrice: marketPrice || price,
    stock: toNumber(record.stock),
    status: record.status || '',
    unit,
    rating: toNumber(record.rating),
    sold: toNumber(record.sold ?? record.saleCount),
    description: record.description || record.subtitle || record.productName || '',
    tags: tags.length ? tags : subtitleTags.slice(0, 3),
    specs: specs.length ? specs : [skuName, unit].filter(Boolean)
  }
}

function normalizeTraceRecord(record) {
  if (!record) return null
  return {
    ...record,
    image: displayImageUrl(record.image || record.productImage),
    nodes: Array.isArray(record.nodes) ? record.nodes : []
  }
}

function emptyProductDetail() {
  return {
    product: null,
    certifications: [],
    reviews: [],
    traceBatch: null,
    trustSummary: {}
  }
}

function normalizeProductDetail(payload) {
  const source = payload?.product || payload
  if (!source) return emptyProductDetail()

  const product = normalizeProduct(source)
  const certifications = Array.isArray(payload?.certifications) ? payload.certifications : []
  const reviews = Array.isArray(payload?.reviews) ? payload.reviews : []
  const traceBatch = payload?.traceBatch || null
  const trustSummary = payload?.trustSummary || {
    certificationCount: certifications.length,
    reviewCount: reviews.length,
    averageScore: product.rating,
    hasTrace: Boolean(product.traceCode || traceBatch?.traceCode),
    traceCode: product.traceCode || traceBatch?.traceCode || '',
    tracePath: product.tracePath || traceBatch?.tracePath || '',
    evidenceLevel: ''
  }

  product.traceCode = product.traceCode || trustSummary.traceCode || traceBatch?.traceCode
  product.tracePath = product.tracePath || trustSummary.tracePath || traceBatch?.tracePath
  product.rating = toNumber(trustSummary.averageScore, product.rating)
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
    const url = result?.data?.url || result?.data?.fileUrl || result?.url
    if (url) {
      return { url, displayUrl: displayImageUrl(url), mode: 'remote' }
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
    return JSON.parse(localStorage.getItem(farmerProductsKey) || '[]').map(normalizeProduct)
  } catch {
    return []
  }
}

function saveLocalFarmerProduct(product) {
  const rows = readLocalFarmerProducts()
  const next = rows.filter((item) => String(item.id) !== String(product.id))
  next.unshift(normalizeProduct(product))
  localStorage.setItem(farmerProductsKey, JSON.stringify(next))
}

export async function fetchProducts(params = {}) {
  try {
    const result = await request({
      url: '/agri/shop-bff/products',
      method: 'get',
      params
    })
    return readRows(result).map(normalizeProduct)
  } catch {}
  return []
}

export async function fetchFeaturedProducts(limit = 4) {
  try {
    const result = await request({
      url: '/agri/shop-bff/products/featured',
      method: 'get',
      params: { limit }
    })
    return readRows(result).map(normalizeProduct)
  } catch {}
  return []
}

export async function fetchHomeSummary() {
  const fallback = {
    cityCount: 0,
    onSaleProductCount: 0,
    saleCount: 0,
    traceBatchCount: 0,
    orderCount: 0,
    finishedOrderCount: 0,
    sellerCount: 0,
    fulfillmentRate: '0%'
  }
  try {
    const result = await request({
      url: '/agri/shop-bff/products/home-summary',
      method: 'get'
    })
    return { ...fallback, ...readData(result, fallback) }
  } catch {}
  return fallback
}

export async function fetchProductDetail(id) {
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
  return emptyProductDetail()
}

export async function fetchSellers(params = {}) {
  try {
    const result = await request({
      url: '/agri/supplier/list',
      method: 'get',
      params
    })
    return readRows(result).map((item) => ({
      ...item,
      id: item.id || item.sellerId,
      supplierName: item.supplierName || item.shopName || item.shop_name || '',
      city: item.city || [item.province, item.district].filter(Boolean).join('') || '',
      image: displayImageUrl(item.image || item.coverImage),
      level: item.level || item.sellerType || '合作主体',
      score: toNumber(item.score),
      productCount: toNumber(item.productCount),
      highlights: toArray(item.highlights || item.remark).slice(0, 3),
      contact: item.contact || item.contactName || item.contact_name || '',
      phone: item.phone || item.contactPhone || item.contact_phone || ''
    }))
  } catch {}
  return []
}

export async function fetchTraceRecords(params = {}) {
  try {
    const result = await request({
      url: '/agri/trace/list',
      method: 'get',
      params
    })
    return readRows(result).map(normalizeTraceRecord).filter(Boolean)
  } catch {}
  return []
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
  return null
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
    return { code: 200, msg: '农户注册已保存，等待后台审核', data: profile }
  }
}

export async function fetchFarmerProducts(farmerId) {
  try {
    const result = await request({
      url: '/agri/product/farmer/list',
      method: 'get',
      params: { farmerId }
    })
    return readRows(result).map(normalizeProduct)
  } catch {}
  return readLocalFarmerProducts().filter((item) => !farmerId || String(item.farmerId) === String(farmerId))
}

export async function publishFarmerProduct(payload) {
  const product = normalizeProduct({
    id: 'FP' + Date.now(),
    sourceType: '农户发布',
    isFarmerProduct: '1',
    auditStatus: '待审核',
    status: '待审核',
    unit: payload.unit || '份',
    marketPrice: Number(payload.price || 0),
    rating: 0,
    sold: 0,
    image: payload.image || '',
    tags: payload.tags || ['农户直供', '等待审核'],
    specs: payload.specs || ['农户自主发布', '平台审核后上架'],
    traceCode: '',
    createTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
    ...payload
  })
  try {
    const result = await request({
      url: '/agri/product/farmer/publish',
      method: 'post',
      data: product
    })
    const data = normalizeProduct(result?.data || product)
    saveLocalFarmerProduct(data)
    return { code: 200, msg: result?.msg || '农产品发布成功，等待后台审核', data }
  } catch {
    saveLocalFarmerProduct(product)
    return { code: 200, msg: '农产品已本地保存，后台服务恢复后请重新提交', data: product }
  }
}

function buildLocalShopUser(payload) {
  const account = payload.account || payload.username || payload.phone || payload.nickname || 'shop-user'
  return {
    id: 'U' + Date.now(),
    userName: account,
    nickname: payload.nickname || account,
    phone: /^1[3-9]\d{9}$/.test(account) ? account : payload.phone || '',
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
    roleType: data.roleType || user.roleType || fallback.roleType || 'CONSUMER',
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
    return { code: 200, msg: '订单已本地保存', data: order }
  }
}