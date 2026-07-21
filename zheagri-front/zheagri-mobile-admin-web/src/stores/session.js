import { defineStore } from 'pinia'

const tokenKey = 'zheagri_mobile_token'
const profileKey = 'zheagri_mobile_profile'

function readJson(key, fallback) {
  try {
    return JSON.parse(localStorage.getItem(key) || 'null') || fallback
  } catch {
    return fallback
  }
}

function normalizeAccountType(value) {
  const text = String(value || '').toLowerCase()
  if (['2', 'farmer', 'seller', '农户', '卖家'].some((item) => text.includes(item))) return 'farmer'
  return 'consumer'
}

function normalizeAuditStatus(value) {
  const text = String(value || '').toUpperCase()
  if (['1', 'APPROVED', 'PASS', 'PASSED', '已通过', '审核通过'].includes(text)) return 'APPROVED'
  if (['2', 'REJECTED', 'FAIL', 'FAILED', '已驳回', '审核驳回'].includes(text)) return 'REJECTED'
  if (['0', 'PENDING', 'WAITING', '待审核', '审核中'].includes(text)) return 'PENDING'
  return value ? text : ''
}

const defaultProfile = {
  accountId: '',
  username: '',
  name: '',
  phone: '',
  accountType: 'consumer',
  roleName: '消费者',
  farmerAuditStatus: '',
  supplierName: '',
  city: '',
  address: ''
}

export const useSessionStore = defineStore('session', {
  state: () => ({
    token: localStorage.getItem(tokenKey) || '',
    profile: {
      ...defaultProfile,
      ...readJson(profileKey, {})
    }
  }),
  getters: {
    isLogin: (state) => Boolean(state.token),
    accountType: (state) => normalizeAccountType(state.profile.accountType || state.profile.roleType),
    isFarmer() {
      return this.accountType === 'farmer'
    },
    isConsumer() {
      return this.accountType === 'consumer'
    },
    farmerAuditStatus: (state) => normalizeAuditStatus(state.profile.farmerAuditStatus || state.profile.auditStatus),
    canPublish() {
      return this.isFarmer && this.farmerAuditStatus === 'APPROVED'
    }
  },
  actions: {
    signIn(payload = {}) {
      const data = payload.data || payload.user || payload.profile || payload
      const accountType = normalizeAccountType(data.accountType || data.roleType || data.userType || data.role || data.account_type)
      const farmerAuditStatus = normalizeAuditStatus(data.farmerAuditStatus || data.auditStatus || data.audit_status)
      this.token = payload.token || data.token || data.access_token || data.accessToken || 'zheagri-mobile-local-token'
      this.profile = {
        ...defaultProfile,
        ...this.profile,
        ...data,
        accountId: data.accountId || data.userId || data.id || data.account_id || this.profile.accountId,
        username: data.username || data.userName || this.profile.username,
        name: data.name || data.nickName || data.nickname || data.farmerName || data.username || this.profile.name,
        phone: data.phone || data.mobile || this.profile.phone,
        accountType,
        roleName: accountType === 'farmer' ? '农户' : '消费者',
        farmerAuditStatus,
        supplierName: data.supplierName || data.farmName || data.shopName || this.profile.supplierName
      }
      localStorage.setItem(tokenKey, this.token)
      localStorage.setItem(profileKey, JSON.stringify(this.profile))
    },
    updateProfile(payload = {}) {
      this.profile = {
        ...this.profile,
        ...payload,
        accountType: normalizeAccountType(payload.accountType || payload.roleType || this.profile.accountType),
        farmerAuditStatus: normalizeAuditStatus(payload.farmerAuditStatus || payload.auditStatus || this.profile.farmerAuditStatus)
      }
      localStorage.setItem(profileKey, JSON.stringify(this.profile))
    },
    signOut() {
      this.token = ''
      this.profile = { ...defaultProfile }
      localStorage.removeItem(tokenKey)
      localStorage.removeItem(profileKey)
    }
  }
})
