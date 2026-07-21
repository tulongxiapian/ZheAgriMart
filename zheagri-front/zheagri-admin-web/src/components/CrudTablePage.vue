
<template>
  <section class="page-shell">
    <div class="page-heading">
      <div>
        <p class="eyebrow">{{ eyebrow }}</p>
        <h1>{{ title }}</h1>
      </div>
      <div class="heading-actions">
        <el-button :icon="Refresh" :loading="tableLoading || metricsLoading" @click="resetQuery">刷新</el-button>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增</el-button>
      </div>
    </div>

    <div class="metric-grid" v-if="displayMetrics.length" v-loading="metricsLoading">
      <MetricCard
        v-for="item in displayMetrics"
        :key="item.label"
        :label="item.label"
        :value="item.value"
        :trend="item.trend"
        :tone="item.tone"
        :icon="item.icon"
      />
    </div>

    <el-card class="table-panel" shadow="never">
      <div class="filter-bar">
        <el-input
          v-model="query.keyword"
          :prefix-icon="Search"
          :placeholder="keywordPlaceholder"
          clearable
          @keyup.enter="loadData"
          @clear="loadData"
        />
        <template v-for="filter in filters" :key="filter.prop">
          <el-select
            v-if="filter.type === 'select'"
            v-model="query[filter.prop]"
            :placeholder="filter.label"
            clearable
            @change="loadData"
            @clear="loadData"
          >
            <el-option
              v-for="option in filter.options"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
          <el-date-picker
            v-else-if="filter.type === 'date'"
            v-model="query[filter.prop]"
            type="date"
            :placeholder="filter.label"
            value-format="YYYY-MM-DD"
            @change="loadData"
          />
        </template>
        <el-button type="primary" :icon="Search" :loading="tableLoading" @click="loadData">查询</el-button>
      </div>

      <el-table v-loading="tableLoading" :data="filteredRows" :row-key="rowKey" height="520">
        <el-table-column type="selection" width="48" />
        <el-table-column
          v-for="column in columns"
          :key="column.prop"
          :prop="column.prop"
          :label="column.label"
          :min-width="column.minWidth || 120"
          :width="column.width"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <el-image
              v-if="column.type === 'image'"
              class="table-thumb"
              :src="displayImageUrl(row[column.prop])"
              :preview-src-list="row[column.prop] ? [displayImageUrl(row[column.prop])] : []"
              preview-teleported
              fit="cover"
            />
            <el-tag
              v-else-if="column.type === 'tag'"
              :type="tagType(row[column.prop], column.tagMap)"
              effect="light"
            >
              {{ row[column.prop] }}
            </el-tag>
            <el-progress
              v-else-if="column.type === 'progress'"
              :percentage="Number(row[column.prop] || 0)"
              :stroke-width="8"
            />
            <span v-else-if="column.type === 'money'">¥{{ formatMoney(row[column.prop]) }}</span>
            <span v-else>{{ row[column.prop] }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" :icon="Delete" @click="removeRow(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px">
      <el-form :model="form" label-width="96px">
        <el-form-item v-for="field in formFields" :key="field.prop" :label="field.label">
          <el-select v-if="field.type === 'select'" v-model="form[field.prop]" clearable>
            <el-option
              v-for="option in field.options"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
          <el-input-number v-else-if="field.type === 'number'" v-model="form[field.prop]" :min="0" controls-position="right" />
          <el-date-picker v-else-if="field.type === 'date'" v-model="form[field.prop]" value-format="YYYY-MM-DD" />
          <el-input v-else-if="field.type === 'textarea'" v-model="form[field.prop]" type="textarea" :rows="3" />
          <el-input v-else v-model="form[field.prop]" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Delete, Edit, Plus, Refresh, Search } from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import MetricCard from '@/components/MetricCard.vue'
import { createResource, dataOf, getModuleMetrics, listResource, removeResource, rowsOf, updateResource } from '@/api/agri'

const props = defineProps({
  eyebrow: { type: String, default: '浙里优农' },
  title: { type: String, required: true },
  keywordPlaceholder: { type: String, default: '请输入关键词' },
  metrics: { type: Array, default: () => [] },
  filters: { type: Array, default: () => [] },
  columns: { type: Array, required: true },
  rows: { type: Array, default: () => [] },
  formFields: { type: Array, required: true },
  serviceName: { type: String, default: '' },
  rowKey: { type: String, default: 'id' }
})

const route = useRoute()
const query = reactive({ keyword: '' })
const localRows = ref([])
const realMetrics = ref([])
const form = reactive({})
const dialogVisible = ref(false)
const editingId = ref(null)
const tableLoading = ref(false)
const metricsLoading = ref(false)
const saving = ref(false)

watch(
  () => props.rows,
  (value) => {
    if (!props.serviceName) {
      localRows.value = value.map((item) => ({ ...item }))
    }
  },
  { immediate: true }
)

watch(
  () => route.fullPath,
  () => {
    applyRouteQuery()
    loadData()
  }
)

onMounted(() => {
  applyRouteQuery()
  loadData()
  loadMetrics()
})

const dialogTitle = computed(() => (editingId.value ? '编辑' + props.title : '新增' + props.title))

const filteredRows = computed(() => {
  const keyword = query.keyword.trim().toLowerCase()
  return localRows.value.filter((row) => {
    const keywordMatched = !keyword || Object.values(row).some((value) => String(value).toLowerCase().includes(keyword))
    const filterMatched = props.filters.every((filter) => !query[filter.prop] || row[filter.prop] === query[filter.prop])
    return keywordMatched && filterMatched
  })
})

const displayMetrics = computed(() => (props.serviceName ? realMetrics.value : props.metrics))

function applyRouteQuery() {
  query.keyword = textParam(route.query.keyword)
  props.filters.forEach((filter) => {
    query[filter.prop] = textParam(route.query[filter.prop])
  })
}

function textParam(value) {
  if (Array.isArray(value)) return value[0] || ''
  return value == null ? '' : String(value)
}

function displayImageUrl(url) {
  const text = String(url || '').trim()
  if (!text) return ''
  if (/^(https?:)?\/\//i.test(text) || text.startsWith('data:') || text.startsWith('blob:')) return text
  const base = String(import.meta.env.VITE_APP_BASE_API || '').trim().replace(/\/$/, '')
  if (text.startsWith('/dev-api/')) return text
  if (text.startsWith('/agri/')) return (base && base !== '/' ? base : '') + text
  return text
}

function formatMoney(value) {
  return Number(value || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

function tagType(value, tagMap = {}) {
  return tagMap[value] || 'info'
}

function rowId(row) {
  return row?.[props.rowKey] ?? row?.id
}

function queryParams() {
  const params = {}
  Object.keys(query).forEach((key) => {
    if (query[key]) params[key] = query[key]
  })
  return params
}

async function loadMetrics() {
  if (!props.serviceName) {
    realMetrics.value = []
    return
  }
  metricsLoading.value = true
  try {
    const data = dataOf(await getModuleMetrics(props.serviceName), [])
    realMetrics.value = Array.isArray(data) ? data : []
  } catch {
    realMetrics.value = []
  } finally {
    metricsLoading.value = false
  }
}

async function loadData() {
  if (!props.serviceName) {
    localRows.value = props.rows.map((item) => ({ ...item }))
    return
  }
  tableLoading.value = true
  try {
    const result = await listResource(props.serviceName, queryParams())
    localRows.value = rowsOf(result).map((item) => ({ ...item }))
  } catch {
    localRows.value = []
    ElMessage.error(props.title + '数据加载失败')
  } finally {
    tableLoading.value = false
  }
}

function resetForm() {
  Object.keys(form).forEach((key) => delete form[key])
  props.formFields.forEach((field) => {
    form[field.prop] = field.defaultValue ?? ''
  })
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = rowId(row)
  resetForm()
  Object.assign(form, row)
  dialogVisible.value = true
}

async function submitForm() {
  saving.value = true
  try {
    if (props.serviceName) {
      const result = editingId.value
        ? await updateResource(props.serviceName, editingId.value, { ...form })
        : await createResource(props.serviceName, { ...form })
      const saved = dataOf(result, { [props.rowKey]: editingId.value || Date.now(), ...form })
      if (editingId.value) {
        localRows.value = localRows.value.map((row) => (rowId(row) === editingId.value ? { ...row, ...saved } : row))
      } else {
        localRows.value.unshift(saved)
      }
      await loadData()
      await loadMetrics()
    } else if (editingId.value) {
      localRows.value = localRows.value.map((row) => (rowId(row) === editingId.value ? { ...row, ...form } : row))
    } else {
      localRows.value.unshift({ id: Date.now(), ...form })
    }
    dialogVisible.value = false
    ElMessage.success('已保存')
  } finally {
    saving.value = false
  }
}

function removeRow(row) {
  ElMessageBox.confirm('确认删除这条数据？', '删除确认', { type: 'warning' }).then(async () => {
    const id = rowId(row)
    if (props.serviceName) {
      await removeResource(props.serviceName, id)
      await loadMetrics()
    }
    localRows.value = localRows.value.filter((item) => rowId(item) !== id)
    ElMessage.success('已删除')
  })
}

function resetQuery() {
  query.keyword = ''
  props.filters.forEach((filter) => {
    query[filter.prop] = ''
  })
  loadData()
  loadMetrics()
}
</script>

<style scoped>
.table-thumb {
  width: 52px;
  height: 52px;
  border-radius: 6px;
  overflow: hidden;
  background: #f3f4f6;
}
</style>
