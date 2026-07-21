
import axios from 'axios'
import { showToast } from 'vant'
import { useSessionStore } from '@/stores/session'

const service = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 45000
})

const localTokenPrefixes = [
  'local-',
  'local:',
  'local-preview-token',
  'local-consumer-token',
  'local-farmer-token',
  'zheagri-mobile-local-token'
]

function isLocalToken(token) {
  return Boolean(token) && localTokenPrefixes.some((prefix) => String(token).startsWith(prefix))
}

function isAuthError(data, status) {
  const code = data?.code ?? data?.status ?? status
  return Number(code) === 401 || Number(code) === 403
}

function shouldSilence(config, data, status) {
  if (config?.silent) return true
  const session = useSessionStore()
  return isLocalToken(session.token) && isAuthError(data, status)
}

service.interceptors.request.use((config) => {
  const session = useSessionStore()
  if (session.token && !isLocalToken(session.token)) {
    config.headers.Authorization = 'Bearer ' + session.token
  }
  return config
})

service.interceptors.response.use(
  (response) => {
    const data = response.data
    if (data && typeof data === 'object' && 'code' in data && data.code !== 200) {
      if (!shouldSilence(response.config, data, response.status)) {
        showToast(data.msg || '请求处理失败')
      }
      return Promise.reject(data)
    }
    return data
  },
  (error) => {
    const data = error?.response?.data
    const status = error?.response?.status
    if (!shouldSilence(error?.config, data, status)) {
      showToast(data?.msg || error.message || '网络请求失败')
    }
    return Promise.reject(error)
  }
)

export default service
