<template>
  <section class="page-hero compact-hero">
    <div>
      <span class="eyebrow">Trace</span>
      <h1>质量溯源</h1>
      <p>查看商品批次、产地、检测和仓配节点，让买家清楚知道农产品从哪里来。</p>
    </div>
  </section>

  <section class="trace-query-panel">
    <el-input
      v-model.trim="traceCode"
      placeholder="输入溯源码或批次号"
      clearable
      @keyup.enter="queryTrace"
    >
      <template #prefix>
        <el-icon><Search /></el-icon>
      </template>
    </el-input>
    <el-button type="primary" @click="queryTrace">查询</el-button>
    <el-button v-if="activeCode" @click="clearTrace">查看全部</el-button>
  </section>

  <section class="trace-list">
    <el-empty v-if="!rows.length" description="未找到溯源记录" />
    <article v-for="record in rows" :key="record.id || record.traceCode" class="trace-card">
      <img :src="record.image" :alt="record.productName" referrerpolicy="no-referrer" />
      <div class="trace-main">
        <div class="trace-title">
          <div>
            <h2>{{ record.productName }}</h2>
            <p>{{ record.origin }} · {{ record.sellerName }}</p>
          </div>
          <el-tag :type="record.checkStatus === '已检测' ? 'success' : 'warning'">{{ record.checkStatus }}</el-tag>
        </div>
        <div class="trace-code">
          <span>批次号：{{ record.batchNo }}</span>
          <span>溯源码：{{ record.traceCode }}</span>
          <span>{{ record.coldChain }}</span>
        </div>
        <el-steps :active="record.checkStatus === '已检测' ? 3 : 2" finish-status="success">
          <el-step v-for="node in record.nodes" :key="node.title" :title="node.title" :description="node.desc" />
        </el-steps>
        <div class="trace-card-actions">
          <RouterLink :to="{ path: '/trace', query: { code: record.traceCode } }">
            <el-button link type="primary">
              <el-icon><Link /></el-icon>
              固定链接
            </el-button>
          </RouterLink>
          <el-button link type="primary" @click="copyTraceUrl(record)">
            <el-icon><CopyDocument /></el-icon>
            复制链接
          </el-button>
        </div>
      </div>
    </article>
  </section>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { traceRecords } from '@/data/products'
import { buildTraceUrl, fetchTraceRecordByCode, fetchTraceRecords } from '@/api/shop'

const route = useRoute()
const router = useRouter()
const rows = ref(traceRecords)
const traceCode = ref('')
const activeCode = ref('')

function normalizeRecord(record) {
  if (!record) {
    return null
  }
  return {
    ...record,
    nodes: Array.isArray(record.nodes) ? record.nodes : []
  }
}

async function loadRecords(code = route.query.code) {
  activeCode.value = typeof code === 'string' ? code.trim() : ''
  traceCode.value = activeCode.value
  if (activeCode.value) {
    const record = normalizeRecord(await fetchTraceRecordByCode(activeCode.value))
    rows.value = record ? [record] : []
    return
  }
  rows.value = (await fetchTraceRecords()).map(normalizeRecord).filter(Boolean)
}

function queryTrace() {
  const code = traceCode.value.trim()
  router.push({ path: '/trace', query: code ? { code } : {} })
}

function clearTrace() {
  router.push({ path: '/trace' })
}

async function writeClipboard(text) {
  if (navigator.clipboard?.writeText) {
    await navigator.clipboard.writeText(text)
    return
  }
  const input = document.createElement('textarea')
  input.value = text
  input.setAttribute('readonly', '')
  input.style.position = 'fixed'
  input.style.opacity = '0'
  document.body.appendChild(input)
  input.select()
  document.execCommand('copy')
  document.body.removeChild(input)
}

async function copyTraceUrl(record) {
  try {
    await writeClipboard(buildTraceUrl(record.traceCode))
    ElMessage.success('溯源链接已复制')
  } catch {
    ElMessage.warning('复制失败，请手动复制')
  }
}

watch(() => route.query.code, (code) => loadRecords(code))

onMounted(() => {
  loadRecords()
})
</script>