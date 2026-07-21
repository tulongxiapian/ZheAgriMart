import request from '@/utils/request'

export const serviceBase = {
  product: '/agri/product',
  order: '/agri/order',
  stock: '/agri/stock',
  trace: '/agri/trace',
  supplier: '/agri/supplier',
  marketing: '/agri/marketing',
  logistics: '/agri/logistics',
  settlement: '/agri/settlement',
  statistics: '/agri/statistics',
  adminBff: '/agri/admin-bff'
}

export function rowsOf(result) {
  if (Array.isArray(result)) return result
  if (Array.isArray(result?.rows)) return result.rows
  if (Array.isArray(result?.data?.rows)) return result.data.rows
  if (Array.isArray(result?.data)) return result.data
  return []
}

export function dataOf(result, fallback = {}) {
  return result?.data || result || fallback
}

export function pingService(serviceName) {
  return request({
    url: serviceBase[serviceName] + '/ping',
    method: 'get'
  })
}

export function listResource(serviceName, params) {
  return request({
    url: serviceBase[serviceName] + '/list',
    method: 'get',
    params
  })
}

export function createResource(serviceName, data) {
  return request({
    url: serviceBase[serviceName],
    method: 'post',
    data
  })
}

export function updateResource(serviceName, id, data) {
  return request({
    url: serviceBase[serviceName] + '/' + id,
    method: 'put',
    data
  })
}

export function removeResource(serviceName, id) {
  return request({
    url: serviceBase[serviceName] + '/' + id,
    method: 'delete'
  })
}

export function getStatisticsDashboard(range) {
  return request({
    url: serviceBase.statistics + '/dashboard',
    method: 'get',
    params: { range }
  })
}

export function getDashboard() {
  return request({
    url: serviceBase.adminBff + '/dashboard',
    method: 'get'
  })
}

export function getModuleMetrics(module) {
  return request({
    url: serviceBase.adminBff + '/module-metrics/' + module,
    method: 'get'
  })
}

export function getRoles() {
  return request({
    url: serviceBase.adminBff + '/roles',
    method: 'get'
  })
}

export function listAdminUsers(params) {
  return request({
    url: serviceBase.adminBff + '/users/list',
    method: 'get',
    params
  })
}

export function createAdminUser(data) {
  return request({
    url: serviceBase.adminBff + '/users',
    method: 'post',
    data
  })
}

export function updateAdminUser(id, data) {
  return request({
    url: serviceBase.adminBff + '/users/' + id,
    method: 'put',
    data
  })
}

export function removeAdminUser(id) {
  return request({
    url: serviceBase.adminBff + '/users/' + id,
    method: 'delete'
  })
}