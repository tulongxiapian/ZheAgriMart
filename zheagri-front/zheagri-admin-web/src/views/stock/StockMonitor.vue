<template>
  <CrudTablePage
    service-name="stock"
    title="库存监控"
    eyebrow="商品供应"
    keyword-placeholder="SKU / 仓库"
    :filters="filters"
    :columns="columns"
    :form-fields="formFields"
  />
</template>

<script setup>
import CrudTablePage from '@/components/CrudTablePage.vue'

const filters = [
  { prop: 'warehouse', label: '仓库', type: 'select', options: ['杭州中心仓', '临安产地仓', '湖州茶仓'].map((value) => ({ label: value, value })) },
  { prop: 'status', label: '状态', type: 'select', options: ['正常', '预警'].map((value) => ({ label: value, value })) }
]
const columns = [
  { prop: 'skuName', label: 'SKU 名称', minWidth: 180 },
  { prop: 'warehouse', label: '仓库', minWidth: 140 },
  { prop: 'quantity', label: '当前库存', width: 120 },
  { prop: 'safetyStock', label: '安全库存', width: 120 },
  { prop: 'turnover', label: '周转率', type: 'progress', minWidth: 160 },
  { prop: 'status', label: '状态', type: 'tag', width: 100, tagMap: { 正常: 'success', 预警: 'warning' } }
]
const formFields = [
  { prop: 'skuName', label: 'SKU 名称' },
  { prop: 'warehouse', label: '仓库', type: 'select', options: filters[0].options },
  { prop: 'quantity', label: '当前库存', type: 'number' },
  { prop: 'safetyStock', label: '安全库存', type: 'number' },
  { prop: 'turnover', label: '周转率', type: 'number' },
  { prop: 'status', label: '状态', type: 'select', options: filters[1].options, defaultValue: '正常' }
]
</script>
