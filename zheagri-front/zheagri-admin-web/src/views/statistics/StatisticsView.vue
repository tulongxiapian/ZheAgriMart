<template>
  <section class="page-shell">
    <div class="page-heading">
      <div>
        <p class="eyebrow">经营增长</p>
        <h1>经营统计</h1>
      </div>
      <el-segmented v-model="range" :options="rangeOptions" />
    </div>

    <div class="metric-grid" v-loading="loading">
      <MetricCard v-for="item in metrics" :key="item.label" v-bind="item" />
    </div>

    <div class="stats-layout">
      <el-card class="panel-card" shadow="never" v-loading="loading">
        <template #header>
          <div class="panel-title">
            <span>城市销售排行</span>
            <small>{{ rangeLabel }}</small>
          </div>
        </template>
        <div v-if="cityRank.length" class="rank-list">
          <div v-for="(item, index) in cityRank" :key="item.city" class="rank-item">
            <b>{{ index + 1 }}</b>
            <span class="rank-name">{{ item.city }}</span>
            <strong>{{ item.amountText }}</strong>
            <el-progress :percentage="item.value" :color="item.color" />
          </div>
        </div>
        <el-empty v-else description="暂无城市销售数据" :image-size="88" />
      </el-card>

      <el-card class="panel-card" shadow="never" v-loading="loading">
        <template #header>
          <div class="panel-title">
            <span>品类贡献</span>
            <small>按已付款订单汇总</small>
          </div>
        </template>
        <div v-if="categoryStats.length" class="category-tiles">
          <div v-for="item in categoryStats" :key="item.name" class="category-tile">
            <span>{{ item.name }}</span>
            <strong>{{ item.amountText }}</strong>
            <em>{{ item.rateText }}</em>
          </div>
        </div>
        <el-empty v-else description="暂无品类销售数据" :image-size="88" />
      </el-card>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import MetricCard from '@/components/MetricCard.vue'
import { dataOf, getStatisticsDashboard } from '@/api/agri'

const rangeOptions = [
  { label: '今日', value: 'today' },
  { label: '最近7天', value: 'sevenDays' },
  { label: '最近30天', value: 'thirtyDays' },
  { label: '全部', value: 'all' }
]
const chartColors = ['#2f9e66', '#2476c7', '#d4861d', '#7557c5', '#d64d43', '#168a8a', '#8b6f47', '#4f6bed']

const range = ref('sevenDays')
const rangeLabel = ref('最近7天')
const loading = ref(false)
const metrics = ref(buildMetrics({}))
const cityRank = ref([])
const categoryStats = ref([])

function buildMetrics(source) {
  const salesAmount = numberOf(source.salesAmount)
  const orderCount = numberOf(source.orderCount)
  const customerPrice = numberOf(source.customerPrice)
  const buyerCount = numberOf(source.buyerCount)
  return [
    { label: '销售额', value: formatMoney(salesAmount), trend: source.salesTrend || '实时订单汇总', tone: 'green', icon: 'Money' },
    { label: '订单量', value: orderCount.toLocaleString('zh-CN'), trend: source.orderTrend || '实时订单汇总', tone: 'blue', icon: 'Tickets' },
    { label: '客单价', value: formatMoney(customerPrice), trend: source.customerPriceTrend || '实时订单汇总', tone: 'orange', icon: 'TrendCharts' },
    { label: '购买用户', value: buyerCount.toLocaleString('zh-CN'), trend: source.buyerTrend || '实时订单汇总', tone: 'purple', icon: 'User' }
  ]
}

function normalizeCityRank(rows = []) {
  return rows.map((item, index) => {
    const value = clampPercent(item.value ?? item.rate)
    return {
      city: item.city || '未设置',
      value,
      color: chartColors[index % chartColors.length],
      amountText: formatCompactMoney(item.amount)
    }
  })
}

function normalizeCategoryStats(rows = []) {
  return rows.map((item) => ({
    name: item.name || '未分类',
    amountText: formatCompactMoney(item.amount),
    rateText: formatPercent(item.rate ?? item.value)
  }))
}

async function loadDashboard() {
  loading.value = true
  try {
    const dashboard = dataOf(await getStatisticsDashboard(range.value))
    rangeLabel.value = dashboard.rangeLabel || rangeOptions.find((item) => item.value === range.value)?.label || ''
    metrics.value = buildMetrics(dashboard.metrics || {})
    cityRank.value = normalizeCityRank(dashboard.cityRank)
    categoryStats.value = normalizeCategoryStats(dashboard.categoryStats)
  } finally {
    loading.value = false
  }
}

function numberOf(value) {
  const number = Number(value)
  return Number.isFinite(number) ? number : 0
}

function clampPercent(value) {
  return Math.max(0, Math.min(100, Number(numberOf(value).toFixed(2))))
}

function formatMoney(value) {
  return '¥' + numberOf(value).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

function formatCompactMoney(value) {
  const number = numberOf(value)
  if (Math.abs(number) >= 10000) {
    return '¥' + (number / 10000).toLocaleString('zh-CN', {
      minimumFractionDigits: 1,
      maximumFractionDigits: 1
    }) + '万'
  }
  return formatMoney(number)
}

function formatPercent(value) {
  return numberOf(value).toLocaleString('zh-CN', {
    minimumFractionDigits: 1,
    maximumFractionDigits: 2
  }) + '%'
}

watch(range, loadDashboard)
onMounted(loadDashboard)
</script>

<style scoped>
.page-shell {
  display: grid;
  gap: 20px;
}

.page-heading,
.panel-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.page-heading h1 {
  margin: 4px 0 0;
  color: #1f2a37;
  font-size: 26px;
  font-weight: 700;
}

.eyebrow {
  margin: 0;
  color: #4f7f60;
  font-size: 13px;
  font-weight: 700;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.stats-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(320px, 0.85fr);
  gap: 16px;
}

.panel-card {
  border: 1px solid #e6ebf2;
  border-radius: 8px;
}

.panel-title span {
  color: #1f2a37;
  font-size: 16px;
  font-weight: 700;
}

.panel-title small {
  color: #7a8699;
  font-size: 13px;
}

.rank-list {
  display: grid;
  gap: 14px;
}

.rank-item {
  display: grid;
  grid-template-columns: 28px minmax(72px, 1fr) auto minmax(160px, 42%);
  align-items: center;
  gap: 12px;
}

.rank-item b {
  display: grid;
  width: 28px;
  height: 28px;
  place-items: center;
  border-radius: 50%;
  background: #eef6f0;
  color: #2f9e66;
  font-size: 13px;
}

.rank-name {
  color: #273449;
  font-weight: 600;
}

.rank-item strong {
  color: #465366;
  font-size: 13px;
  font-weight: 600;
}

.category-tiles {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.category-tile {
  display: grid;
  gap: 8px;
  min-height: 112px;
  padding: 16px;
  border: 1px solid #e6ebf2;
  border-radius: 8px;
  background: linear-gradient(180deg, #ffffff 0%, #f7faf8 100%);
}

.category-tile span {
  color: #607086;
  font-size: 13px;
}

.category-tile strong {
  color: #1f2a37;
  font-size: 24px;
}

.category-tile em {
  color: #2f9e66;
  font-size: 13px;
  font-style: normal;
}

@media (max-width: 1100px) {
  .metric-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .stats-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .page-heading {
    align-items: flex-start;
    flex-direction: column;
  }

  .metric-grid,
  .category-tiles {
    grid-template-columns: 1fr;
  }

  .rank-item {
    grid-template-columns: 28px minmax(0, 1fr) auto;
  }

  .rank-item :deep(.el-progress) {
    grid-column: 2 / -1;
  }
}
</style>