import { computed, ref, shallowRef } from 'vue'
import { defineStore } from 'pinia'
import { ElMessage } from 'element-plus'
import { loginShopUser, registerShopUser } from '@/api/shop'

const storageKey = 'zheagri-shop-user'

function readProfile() {
  if (typeof localStorage === 'undefined') {
    return null
  }
  try {
    return JSON.parse(localStorage.getItem(storageKey) || 'null')
  } catch {
    return null
  }
}

function saveProfile(profile) {
  if (typeof localStorage === 'undefined') {
    return
  }
  if (profile) {
    localStorage.setItem(storageKey, JSON.stringify(profile))
  } else {
    localStorage.removeItem(storageKey)
  }
}

export const useUserStore = defineStore('shopUser', () => {
  const profile = ref(readProfile())
  const loginDialogVisible = ref(false)
  const loginMessage = ref('')
  const loading = ref(false)
  const pendingAction = shallowRef(null)

  const isLoggedIn = computed(() => Boolean(profile.value?.id || profile.value?.token))
  const displayName = computed(() => profile.value?.nickname || profile.value?.userName || profile.value?.phone || '消费者')

  function openLogin(message = '请先登录后继续操作', action = null) {
    loginMessage.value = message
    pendingAction.value = typeof action === 'function' ? action : null
    loginDialogVisible.value = true
  }

  function requireLogin(message, action = null) {
    if (isLoggedIn.value) {
      return true
    }
    openLogin(message, action)
    return false
  }

  function setProfile(nextProfile) {
    profile.value = nextProfile
    saveProfile(nextProfile)
  }

  function runPendingAction() {
    const action = pendingAction.value
    pendingAction.value = null
    if (typeof action === 'function') {
      action()
    }
  }

  async function login(form) {
    loading.value = true
    try {
      const nextProfile = await loginShopUser(form)
      setProfile(nextProfile)
      loginDialogVisible.value = false
      ElMessage.success('登录成功')
      runPendingAction()
      return true
    } finally {
      loading.value = false
    }
  }

  async function register(form) {
    loading.value = true
    try {
      const nextProfile = await registerShopUser(form)
      setProfile(nextProfile)
      loginDialogVisible.value = false
      ElMessage.success('注册并登录成功')
      runPendingAction()
      return true
    } finally {
      loading.value = false
    }
  }

  function logout() {
    setProfile(null)
    pendingAction.value = null
    ElMessage.success('已退出登录')
  }

  return {
    profile,
    loginDialogVisible,
    loginMessage,
    loading,
    isLoggedIn,
    displayName,
    openLogin,
    requireLogin,
    login,
    register,
    logout
  }
})
