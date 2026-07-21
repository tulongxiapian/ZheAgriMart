
<template>
  <main class="login-page">
    <section class="login-visual">
      <div class="login-brand">
        <div class="brand-mark large">浙</div>
        <div>
          <span>浙江特色农产品销售平台</span>
          <h1>浙里优农后台管理系统</h1>
        </div>
      </div>
      <div class="harvest-panel">
        <div v-for="item in loginStats" :key="item.label" class="harvest-row">
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
        </div>
      </div>
    </section>

    <section class="login-card">
      <h2>账号登录</h2>
      <el-form :model="form" size="large" @keyup.enter="handleLogin">
        <el-form-item>
          <el-input v-model="form.username" :prefix-icon="User" placeholder="用户名" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" :prefix-icon="Lock" placeholder="密码" show-password />
        </el-form-item>
        <el-form-item v-if="captchaEnabled">
          <div class="captcha-row">
            <el-input v-model="form.code" :prefix-icon="Key" placeholder="验证码" />
            <button type="button" class="captcha-image" title="刷新验证码" @click="loadCaptcha">
              <img v-if="captchaImage" :src="captchaImage" alt="验证码" />
              <span v-else>刷新</span>
            </button>
          </div>
        </el-form-item>
        <el-button type="primary" size="large" :loading="loading" class="login-button" @click="handleLogin">登录</el-button>
      </el-form>
    </section>
  </main>
</template>

<script setup>
import axios from 'axios'
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Key, Lock, User } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getCodeImg, login } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)
const captchaEnabled = ref(true)
const captchaImage = ref('')
const loginStats = ref([
  { label: '今日成交', value: '加载中' },
  { label: '订单总量', value: '加载中' },
  { label: '活跃卖家', value: '加载中' }
])
const form = reactive({
  username: 'admin',
  password: 'admin123',
  code: '',
  uuid: ''
})

const gatewayRequest = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 15000
})

const directAdminBffRequest = axios.create({
  baseURL: '/admin-bff-direct',
  timeout: 15000
})

function dataOf(result, fallback = {}) {
  return result?.data?.data || result?.data || result || fallback
}

function rowsOf(result) {
  const data = dataOf(result, [])
  if (Array.isArray(data)) return data
  if (Array.isArray(data?.rows)) return data.rows
  if (Array.isArray(result?.rows)) return result.rows
  return []
}

function isSuccess(result) {
  const data = result?.data || result
  return data && (data.code == null || Number(data.code) === 200)
}

function metricByIcon(rows, icon, index, fallback = '--') {
  const iconHit = rows.find((item) => String(item.icon || '') === icon)
  const row = iconHit || rows[index]
  return row?.value == null || row.value === '' ? fallback : String(row.value)
}

async function fetchStats(client, prefix) {
  const [dashboardResult, orderMetricResult] = await Promise.allSettled([
    client.get(prefix + '/dashboard'),
    client.get(prefix + '/module-metrics/order')
  ])
  if (dashboardResult.status !== 'fulfilled' || !isSuccess(dashboardResult.value)) {
    throw new Error('dashboard unavailable')
  }
  const dashboard = dataOf(dashboardResult.value)
  const dashboardMetrics = Array.isArray(dashboard.metrics) ? dashboard.metrics : []
  const orderMetrics = orderMetricResult.status === 'fulfilled' && isSuccess(orderMetricResult.value)
    ? rowsOf(orderMetricResult.value)
    : []

  return [
    { label: '今日成交', value: metricByIcon(dashboardMetrics, 'Money', 0) },
    { label: '订单总量', value: metricByIcon(orderMetrics, 'Tickets', 0) },
    { label: '活跃卖家', value: metricByIcon(dashboardMetrics, 'Shop', 3) }
  ]
}

async function loadLoginStats() {
  try {
    loginStats.value = await fetchStats(gatewayRequest, '/agri/admin-bff')
    return
  } catch {}

  try {
    loginStats.value = await fetchStats(directAdminBffRequest, '/admin-bff')
  } catch {
    loginStats.value = [
      { label: '今日成交', value: '--' },
      { label: '订单总量', value: '--' },
      { label: '活跃卖家', value: '--' }
    ]
  }
}

async function loadCaptcha() {
  try {
    const response = await getCodeImg()
    captchaEnabled.value = response?.captchaEnabled !== false
    form.uuid = response?.uuid || ''
    form.code = ''
    captchaImage.value = response?.img ? 'data:image/jpeg;base64,' + response.img : ''
  } catch {
    captchaEnabled.value = false
    captchaImage.value = ''
    form.uuid = ''
  }
}

async function handleLogin() {
  loading.value = true
  try {
    const response = await login(form)
    userStore.signIn({
      token: response?.token || response?.access_token || response?.data?.token || response?.data?.access_token,
      name: form.username === 'admin' ? '平台管理员' : form.username
    })
    router.replace(route.query.redirect || '/dashboard')
  } catch (error) {
    ElMessage.error(error?.msg || error?.message || '登录失败，请检查账号、密码和验证码')
    await loadCaptcha()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadCaptcha()
  loadLoginStats()
})
</script>
