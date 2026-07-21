
<template>
  <section class="page-shell">
    <div class="page-heading dashboard-heading">
      <div>
        <p class="eyebrow">运营总览</p>
        <h1>浙里优农经营看板</h1>
      </div>
      <el-date-picker v-model="dateRange" type="daterange" start-placeholder="开始日期" end-placeholder="结束日期" />
    </div>

    <div class="metric-grid" v-loading="loading">
      <MetricCard v-for="item in metrics" :key="item.label" v-bind="item" />
    </div>

    <div class="dashboard-grid">
      <el-card class="panel-card" shadow="never" v-loading="statsLoading">
        <template #header>
          <div class="panel-title">
            <span>品类销售占比</span>
            <el-tag type="success">真实统计</el-tag>
          </div>
        </template>
        <div v-if="categories.length" class="category-bars">
          <div v-for="item in categories" :key="item.name" class="category-row">
            <span>{{ item.name }}</span>
            <el-progress :percentage="item.value" :color="item.color" />
          </div>
        </div>
        <el-empty v-else description="暂无品类销售数据" :image-size="88" />
      </el-card>

      <el-card class="panel-card" shadow="never" v-loading="loading">
        <template #header>
          <div class="panel-title">
            <span>待办事项</span>
            <el-badge :value="todoTotal" type="primary" />
          </div>
        </template>
        <div class="todo-list">
          <button
            v-for="item in todos"
            :key="item.title"
            class="todo-item"
            type="button"
            @click="openTodo(item)"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <div>
              <strong>{{ item.title }}</strong>
              <span>{{ item.count }} 条</span>
            </div>
          </button>
        </div>
      </el-card>

      <el-card class="panel-card wide" shadow="never" v-loading="loading">
        <template #header>
          <div class="panel-title">
            <span>最新订单</span>
            <el-button link type="primary" @click="router.push('/order/list')">查看订单</el-button>
          </div>
        </template>
        <el-table :data="recentOrders" height="300">
          <el-table-column prop="id" label="订单编号" min-width="160" />
          <el-table-column prop="product" label="商品" min-width="180" />
          <el-table-column prop="buyer" label="采购方" min-width="150" />
          <el-table-column prop="amount" label="金额" width="120" />
          <el-table-column prop="status" label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="orderTagType(row.status)">
                {{ row.status }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import MetricCard from '@/components/MetricCard.vue'
import { dataOf, getDashboard, getStatisticsDashboard } from '@/api/agri'

const router = useRouter()
const dateRange = ref([])
const loading = ref(false)
const statsLoading = ref(false)
const metrics = ref([
  { label: '今日成交额', value: '￥0.00', trend: 'MySQL实时统计', tone: 'green', icon: 'Money' },
  { label: '待处理订单', value: '0', trend: 'MySQL实时统计', tone: 'blue', icon: 'Tickets' },
  { label: '上架商品', value: '0', trend: 'MySQL实时统计', tone: 'orange', icon: 'Goods' },
  { label: '活跃卖家', value: '0', trend: 'MySQL实时统计', tone: 'purple', icon: 'Shop' }
])
const recentOrders = ref([])
const categories = ref([])

const chartColors = ['#2f9e66', '#2476c7', '#d4861d', '#7557c5', '#d64d43', '#168a8a']
const todoRoutes = [
  { keyword: '待发货', path: '/order/list', query: { orderStatus: '待发货' } },
  { keyword: '库存预警', path: '/stock/monitor', query: { status: '预警' } },
  { keyword: '卖家待审核', path: '/supplier/list', query: { level: '待审核' } },
  { keyword: '结算待复核', path: '/settlement/list', query: { status: '复核中' } }
]

const todos = ref([
  { title: '待发货订单', count: 0, icon: 'Tickets' },
  { title: '库存预警商品', count: 0, icon: 'Warning' },
  { title: '卖家待审核', count: 0, icon: 'UserFilled' },
  { title: '结算待复核', count: 0, icon: 'Wallet' }
].map(normalizeTodo))
const todoTotal = computed(() => todos.value.reduce((sum, item) => sum + Number(item.count || 0), 0))

function normalizeTodo(item) {
  const action = resolveTodoAction(item)
  return {
    ...item,
    count: Number(item.count || 0),
    icon: item.icon || 'Tickets',
    action
  }
}

function resolveTodoAction(item) {
  if (item.path) {
    return { path: item.path, query: item.query || {} }
  }
  const title = String(item.title || '')
  const route = todoRoutes.find((entry) => title.includes(entry.keyword) || entry.keyword.includes(title))
  return route ? { path: route.path, query: route.query } : { path: '/dashboard' }
}

function openTodo(item) {
  router.push(item.action || resolveTodoAction(item))
}

function orderTagType(status) {
  if (status === '已完成') return 'success'
  if (status === '待付款') return 'warning'
  if (status === '待发货') return 'primary'
  return 'info'
}

function normalizeCategoryStats(rows = []) {
  return rows.map((item, index) => ({
    name: item.name || '未分类',
    value: clampPercent(item.rate ?? item.value),
    color: chartColors[index % chartColors.length]
  }))
}

function clampPercent(value) {
  const number = Number(value)
  if (!Number.isFinite(number)) return 0
  return Math.max(0, Math.min(100, Number(number.toFixed(2))))
}

async function loadDashboard() {
  loading.value = true
  try {
    const data = dataOf(await getDashboard())
    if (Array.isArray(data.metrics)) metrics.value = data.metrics
    if (Array.isArray(data.todos)) todos.value = data.todos.map(normalizeTodo)
    if (Array.isArray(data.recentOrders)) recentOrders.value = data.recentOrders
  } finally {
    loading.value = false
  }
}

async function loadCategoryStats() {
  statsLoading.value = true
  try {
    const data = dataOf(await getStatisticsDashboard('sevenDays'))
    categories.value = normalizeCategoryStats(data.categoryStats)
  } finally {
    statsLoading.value = false
  }
}

onMounted(() => {
  loadDashboard()
  loadCategoryStats()
})
</script>
