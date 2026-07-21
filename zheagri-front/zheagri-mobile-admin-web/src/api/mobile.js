import dayjs from 'dayjs'
import request from '@/utils/request'
import { products, sampleConsumer, sampleFarmer, samplePendingFarmer } from '@/mock/mobile'

const accountKey = 'zheagri_mobile_accounts'
const orderKey = 'zheagri_mobile_orders'
const farmerProductKey = 'zheagri_mobile_farmer_products'
const allowMockFallback = import.meta.env.VITE_ALLOW_MOCK_FALLBACK === 'true'

function readJson(key, fallback) {
  try {
    return JSON.parse(localStorage.getItem(key) || 'null') || fallback
  } catch {
    return fallback
  }
}

function writeJson(key, value) {
  localStorage.setItem(key, JSON.stringify(value))
}

function clearJson(key) {
  localStorage.removeItem(key)
}

function apiBasePrefix() {
  const base = String(import.meta.env.VITE_APP_BASE_API || '').trim()
  if (!base || base === '/') return ''
  return base.replace(/\/$/, '')
}

function stripApiPrefix(url) {
  const text = String(url || '').trim()
  const base = apiBasePrefix()
  if (base && text.startsWith(base + '/')) return text.slice(base.length)
  if (text.startsWith('/dev-api/')) return text.replace(/^\/dev-api/, '')
  return text
}

function persistableImage(url) {
  const text = stripApiPrefix(url)
  if (!text || text.startsWith('data:') || text.length > 240) return ''
  return text
}

export function displayImageUrl(url) {
  const text = String(url || '').trim()
  if (!text) return ''
  if (/^(https?:)?\/\//i.test(text) || text.startsWith('data:') || text.startsWith('blob:')) return text
  if (text.startsWith('/dev-api/')) return text
  if (text.startsWith('/agri/')) return apiBasePrefix() + text
  return text
}

function positiveNumericId(value) {
  const number = Number(value)
  return Number.isFinite(number) && number > 0 ? String(Math.trunc(number)) : ''
}

function farmerSellerId(profile = {}) {
  return profile.sellerId || profile.supplierId || positiveNumericId(profile.accountId) || positiveNumericId(profile.userId) || 0
}

function farmerAccountId(profile = {}) {
  return profile.accountId || profile.userId || profile.username || String(farmerSellerId(profile))
}

function farmerDisplayName(profile = {}) {
  return profile.supplierName || profile.farmName || profile.shopName || profile.name || profile.username || ''
}

function farmerQueryParams(profile = {}) {
  return {
    farmerId: farmerSellerId(profile),
    accountId: farmerAccountId(profile),
    sellerName: farmerDisplayName(profile)
  }
}

function backendErrorMessage(error) {
  return error?.msg || error?.data?.msg || error?.response?.data?.msg || error?.message || "后端未响应，请检查网关和商品服务是否启动"
}

function uploadErrorMessage(error) {
  return error?.msg || error?.data?.msg || error?.response?.data?.msg || error?.message || '图片上传失败'
}

export async function uploadProductImage(file) {
  if (!file) return { url: '', remote: false, message: "请选择要上传的图片" }
  const formData = new FormData()
  formData.append('file', file)
  try {
    const result = await request({
      silent: true,
      url: '/agri/product/file-resources/upload',
      method: 'post',
      data: formData
    })
    const payload = result?.data || result || {}
    const url = persistableImage(payload.url || payload.fileUrl)
    return url
      ? { url, displayUrl: displayImageUrl(url), remote: true, fileId: payload.fileId, metadataSaved: payload.metadataSaved !== false }
      : { url: '', remote: false, message: "上传接口未返回图片地址" }
  } catch (error) {
    return { url: '', remote: false, message: uploadErrorMessage(error) }
  }
}

function codeOf(result) {
  return result?.code ?? result?.data?.code
}

function dataOf(result, fallback) {
  return result?.data?.data || result?.data || result || fallback
}

function rowsOf(result, fallback = []) {
  const data = dataOf(result, fallback)
  if (Array.isArray(data)) return data
  if (Array.isArray(data?.rows)) return data.rows
  if (Array.isArray(result?.rows)) return result.rows
  return fallback
}

function nextId(prefix) {
  return prefix + '-' + Date.now() + '-' + Math.floor(Math.random() * 1000)
}

function normalizeAccountType(value) {
  const text = String(value || '').toLowerCase()
  if (['2', 'farmer', 'seller', '农户', '卖家'].some((item) => text.includes(item))) return 'farmer'
  return 'consumer'
}

function normalizeProfile(source = {}) {
  const accountType = normalizeAccountType(source.accountType || source.roleType || source.userType || source.role || source.account_type)
  return {
    accountId: source.accountId || source.userId || source.id || source.account_id || source.username,
    username: source.username || source.userName || '',
    name: source.name || source.nickName || source.nickname || source.farmerName || source.username || '',
    phone: source.phone || source.mobile || '',
    accountType,
    farmerAuditStatus: source.farmerAuditStatus || source.auditStatus || source.audit_status || '',
    supplierName: source.supplierName || source.farmName || source.shopName || '',
    city: source.city || '',
    address: source.address || '',
    mainProducts: source.mainProducts || ''
  }
}

function seedAccounts() {
  const saved = readJson(accountKey, [])
  const samples = [
    { ...sampleConsumer, password: '123456' },
    { ...sampleFarmer, password: '123456' },
    { ...samplePendingFarmer, password: '123456' }
  ]
  const names = new Set(saved.map((item) => item.username))
  const merged = [...saved]
  samples.forEach((item) => {
    if (!names.has(item.username)) merged.push(item)
  })
  writeJson(accountKey, merged)
  return merged
}

function localLogin(form) {
  const accounts = seedAccounts()
  const hit = accounts.find((item) => item.username === form.username && item.password === form.password)
  if (hit) return { token: 'local-' + hit.username, profile: normalizeProfile(hit) }
  const roleGuess = String(form.username || '').toLowerCase().includes('farmer') || String(form.username || '').includes('农')
  const profile = normalizeProfile(roleGuess ? sampleFarmer : sampleConsumer)
  profile.username = form.username || profile.username
  return { token: 'local-preview-token', profile }
}

export async function loginAccount(form) {
  try {
    const result = await request({ silent: true, url: '/auth/login', method: 'post', data: form })
    if (codeOf(result) && codeOf(result) !== 200) throw result
    const payload = dataOf(result, result)
    return {
      token: payload.token || payload.access_token || payload.accessToken || result?.token,
      profile: normalizeProfile(payload.user || payload.profile || payload)
    }
  } catch {
    return localLogin(form)
  }
}

export async function registerConsumer(payload) {
  try {
    const result = await request({ silent: true, url: '/agri/account/mobile/register', method: 'post', data: payload })
    return { token: dataOf(result, {}).token || 'local-consumer-token', profile: normalizeProfile(dataOf(result, payload)) }
  } catch {
    const accounts = seedAccounts()
    const profile = normalizeProfile({
      ...payload,
      accountId: nextId('consumer'),
      accountType: 'consumer',
      name: payload.name || payload.username
    })
    writeJson(accountKey, [...accounts.filter((item) => item.username !== payload.username), { ...profile, password: payload.password }])
    return { token: 'local-' + profile.username, profile }
  }
}

export async function registerFarmer(payload) {
  const submitData = {
    ...payload,
    accountType: 'farmer',
    auditStatus: 'PENDING',
    farmerAuditStatus: 'PENDING'
  }
  try {
    const result = await request({ silent: true, url: '/agri/supplier/farmer/register', method: 'post', data: submitData })
    return { token: dataOf(result, {}).token || 'local-farmer-token', profile: normalizeProfile(dataOf(result, submitData)) }
  } catch {
    const accounts = seedAccounts()
    const profile = normalizeProfile({
      ...submitData,
      accountId: nextId('farmer'),
      name: payload.farmerName || payload.name || payload.username,
      supplierName: payload.farmName || payload.supplierName,
      mainProducts: payload.mainProducts
    })
    writeJson(accountKey, [...accounts.filter((item) => item.username !== payload.username), { ...profile, password: payload.password }])
    return { token: 'local-' + profile.username, profile }
  }
}

export async function listMarketplaceProducts(params = {}) {
  try {
    const result = await request({ silent: true, url: '/agri/product/list', method: 'get', params })
    return rowsOf(result, []).map(normalizeProduct).filter((item) => item.status !== "下架")
  } catch {}
  if (!allowMockFallback) return []
  const local = readJson(farmerProductKey, [])
  return [...products, ...local.filter((item) => item.auditStatus === "已通过" || item.auditStatus === 'APPROVED')].map(normalizeProduct)
}

function normalizeProduct(item) {
  return {
    id: item.id || item.productId || nextId('product'),
    productName: item.productName || item.name || '农产品',
    origin: item.origin || item.city || '浙江',
    sellerName: item.sellerName || item.supplierName || item.farmName || '产地农户',
    farmerId: item.farmerId || item.sellerId || item.accountId || '',
    farmerAccountId: item.farmerAccountId || item.accountId || item.account_id || '',
    category: item.category || '鲜果',
    price: Number(item.price || item.salePrice || 0),
    stock: Number(item.stock || item.stockQty || 0),
    unit: item.unit || item.spec || '份',
    status: item.status || '上架',
    auditStatus: item.auditStatus || item.audit_status || '已通过',
    image: persistableImage(item.image || item.imageUrl || item.coverUrl || item.mainImage) || products[0].image,
    tags: Array.isArray(item.tags) ? item.tags : String(item.tags || '产地直发,平台溯源').split(/[,，、]/).filter(Boolean),
    description: item.description || item.remark || ''
  }
}

export async function createOrder(product, profile, quantity = 1) {
  const order = {
    id: nextId('order'),
    orderNo: 'ZA' + dayjs().format('YYYYMMDDHHmmss'),
    productId: product.id,
    productName: product.productName,
    product: product.productName,
    buyerId: profile.accountId || profile.username,
    buyerName: profile.name || profile.username || '消费者',
    sellerName: product.sellerName,
    farmerId: product.farmerId || '',
    origin: product.origin,
    quantity,
    amount: Number(product.price || 0) * quantity,
    payStatus: '待支付',
    orderStatus: '待付款',
    createTime: dayjs().format('YYYY-MM-DD HH:mm')
  }
  try {
    const result = await request({ silent: true, url: '/agri/order', method: 'post', data: order })
    return dataOf(result, order)
  } catch {
    const rows = readJson(orderKey, [])
    writeJson(orderKey, [order, ...rows])
    return order
  }
}

export async function listMyOrders(profile) {
  try {
    const result = await request({ silent: true, url: '/agri/order/list', method: 'get', params: { accountId: profile.accountId, accountType: profile.accountType } })
    const rows = rowsOf(result, [])
    if (rows.length) return rows
  } catch {}
  const rows = readJson(orderKey, [])
  if (profile.accountType === 'farmer') {
    return rows.filter((item) => item.farmerId === profile.accountId || item.sellerName === profile.supplierName)
  }
  return rows.filter((item) => !profile.accountId || item.buyerId === profile.accountId || item.buyerName === profile.name)
}

export async function updateOrderStatus(id, status) {
  try {
    await request({ silent: true, url: '/agri/order/' + id, method: 'put', data: { orderStatus: status } })
  } catch {}
  const rows = readJson(orderKey, [])
  writeJson(orderKey, rows.map((item) => item.id === id ? { ...item, orderStatus: status, payStatus: status === '待发货' ? '已支付' : item.payStatus } : item))
}

export async function listFarmerProducts(profile) {
  try {
    const result = await request({ silent: true, url: '/agri/product/farmer/list', method: 'get', params: farmerQueryParams(profile) })
    const rows = rowsOf(result, []).map(normalizeProduct)
    clearJson(farmerProductKey)
    return rows
  } catch {}
  if (!allowMockFallback) return []
  const sellerId = String(farmerSellerId(profile))
  const accountId = String(farmerAccountId(profile))
  const sellerName = farmerDisplayName(profile)
  return readJson(farmerProductKey, [])
    .filter((item) => [String(item.farmerId), String(item.sellerId), String(item.farmerAccountId), String(item.accountId)].includes(accountId)
      || [String(item.farmerId), String(item.sellerId)].includes(sellerId)
      || (sellerName && item.sellerName === sellerName))
    .map(normalizeProduct)
}

export async function publishFarmerProduct(profile, payload) {
  const sellerId = farmerSellerId(profile)
  const accountId = farmerAccountId(profile)
  const sellerName = farmerDisplayName(profile)
  const product = normalizeProduct({
    ...payload,
    id: nextId('product'),
    farmerId: sellerId,
    farmerAccountId: accountId,
    accountId,
    sellerId,
    sellerName,
    status: "待审核",
    auditStatus: "待审核",
    image: persistableImage(payload.image),
    origin: payload.origin || profile.city,
    stock: payload.stock || 0
  })
  try {
    const result = await request({ silent: true, url: '/agri/product/farmer/publish', method: 'post', data: product })
    return { ...normalizeProduct(dataOf(result, product)), backendSaved: true }
  } catch (error) {
    return { ...product, backendSaved: false, errorMessage: backendErrorMessage(error) }
  }
}

export async function updateFarmerProduct(profile, id, payload) {
  const sellerId = farmerSellerId(profile)
  const accountId = farmerAccountId(profile)
  const sellerName = farmerDisplayName(profile)
  const product = normalizeProduct({
    ...payload,
    id,
    farmerId: sellerId,
    farmerAccountId: accountId,
    accountId,
    sellerId,
    sellerName,
    status: "待审核",
    auditStatus: "待审核",
    image: persistableImage(payload.image),
    origin: payload.origin || profile.city,
    stock: payload.stock || 0
  })
  try {
    const result = await request({ silent: true, url: '/agri/product/farmer/' + id, method: 'put', data: product })
    return { ...normalizeProduct(dataOf(result, product)), backendSaved: true }
  } catch (error) {
    return { ...product, backendSaved: false, errorMessage: backendErrorMessage(error) }
  }
}

export async function offShelfFarmerProduct(profile, id) {
  try {
    const result = await request({
      silent: true,
      url: '/agri/product/farmer/' + id + '/off-shelf',
      method: 'put',
      data: farmerQueryParams(profile)
    })
    return { ...normalizeProduct(dataOf(result, { id, status: "下架" })), status: "下架", backendSaved: true }
  } catch (error) {
    return { id, status: "下架", backendSaved: false, errorMessage: backendErrorMessage(error) }
  }
}

export async function getFarmerDashboard(profile) {
  const productRows = await listFarmerProducts(profile)
  const orderRows = await listMyOrders(profile)
  const paidAmount = orderRows.reduce((sum, item) => sum + Number(item.amount || 0), 0)
  return {
    productCount: productRows.length,
    pendingProductCount: productRows.filter((item) => ['待审核', 'PENDING'].includes(item.auditStatus)).length,
    orderCount: orderRows.length,
    salesAmount: paidAmount
  }
}
