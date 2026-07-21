import { defineStore } from 'pinia'

const tokenKey = 'zheagri_admin_token'
const profileKey = 'zheagri_admin_profile'

export function normalizeToken(token) {
  const value = String(token || '').trim()
  if (!value || ['undefined', 'null', 'zheagri-preview-token'].includes(value)) {
    return ''
  }
  return value.split('.').length === 3 ? value : ''
}

function readProfile() {
  try {
    return JSON.parse(localStorage.getItem(profileKey) || '{}')
  } catch {
    return {}
  }
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: normalizeToken(localStorage.getItem(tokenKey)),
    profile: {
      name: '平台管理员',
      role: 'ADMIN',
      dept: '平台运营中心',
      ...readProfile()
    }
  }),
  actions: {
    signIn(payload = {}) {
      const token = normalizeToken(payload.token)
      if (!token) {
        this.signOut()
        throw new Error('登录响应中没有有效令牌')
      }
      this.token = token
      this.profile = {
        name: payload.name || '平台管理员',
        role: payload.role || 'ADMIN',
        dept: payload.dept || '平台运营中心'
      }
      localStorage.setItem(tokenKey, this.token)
      localStorage.setItem(profileKey, JSON.stringify(this.profile))
    },
    signOut() {
      this.token = ''
      localStorage.removeItem(tokenKey)
      localStorage.removeItem(profileKey)
    }
  }
})