import axios from 'axios'
import { ElMessage } from 'element-plus'

const shopUserKey = 'zheagri-shop-user'

const service = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 45000
})

function readShopToken() {
  if (typeof localStorage === 'undefined') {
    return ''
  }
  try {
    const profile = JSON.parse(localStorage.getItem(shopUserKey) || 'null')
    return profile?.token || profile?.accessToken || ''
  } catch {
    return ''
  }
}

service.interceptors.request.use(
  (config) => {
    const token = readShopToken()
    if (token) {
      config.headers = config.headers || {}
      config.headers.Authorization = token.startsWith('Bearer ') ? token : 'Bearer ' + token
    }
    return config
  },
  (error) => Promise.reject(error)
)

service.interceptors.response.use(
  (response) => {
    const data = response.data
    if (data && typeof data === 'object' && 'code' in data && data.code !== 200) {
      ElMessage.error(data.msg || '请求处理失败')
      return Promise.reject(data)
    }
    return data
  },
  (error) => {
    return Promise.reject(error)
  }
)

export default service
