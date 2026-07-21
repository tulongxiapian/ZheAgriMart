import axios from 'axios'
import { ElMessage } from 'element-plus'
import { normalizeToken, useUserStore } from '@/stores/user'

const service = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 45000
})

function redirectToLogin() {
  if (window.location.pathname === '/login') {
    return
  }
  const redirect = encodeURIComponent(window.location.pathname + window.location.search)
  window.location.href = `/login?redirect=${redirect}`
}

service.interceptors.request.use((config) => {
  const userStore = useUserStore()
  const token = normalizeToken(userStore.token)
  if (token) {
    config.headers.Authorization = 'Bearer ' + token
  } else if (userStore.token) {
    userStore.signOut()
  }
  return config
})

service.interceptors.response.use(
  (response) => {
    const data = response.data
    if (data && typeof data === 'object' && 'code' in data && data.code !== 200) {
      if (data.code === 401) {
        useUserStore().signOut()
        redirectToLogin()
      }
      ElMessage.error(data.msg || '请求处理失败')
      return Promise.reject(data)
    }
    return data
  },
  (error) => {
    if (error?.response?.status === 401) {
      useUserStore().signOut()
      redirectToLogin()
    }
    ElMessage.error(error?.response?.data?.msg || error.message || '网络请求失败')
    return Promise.reject(error)
  }
)

export default service