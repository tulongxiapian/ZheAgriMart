<template>
  <CrudTablePage
    service-name="settlement"
    title="财务结算"
    eyebrow="交易履约"
    keyword-placeholder="账单号 / 卖家"
    :filters="filters"
    :columns="columns"
    :form-fields="formFields"
  />
</template>

<script setup>
import CrudTablePage from '@/components/CrudTablePage.vue'

const filters = [
  { prop: 'period', label: '账期', type: 'select', options: ['2026-07', '2026-06'].map((value) => ({ label: value, value })) },
  { prop: 'status', label: '状态', type: 'select', options: ['待结算', '复核中', '已结算'].map((value) => ({ label: value, value })) }
]
const columns = [
  { prop: 'billNo', label: '账单号', minWidth: 170 },
  { prop: 'supplierName', label: '卖家', minWidth: 150 },
  { prop: 'period', label: '账期', width: 110 },
  { prop: 'payable', label: '应结金额', type: 'money', width: 130 },
  { prop: 'commission', label: '平台佣金', type: 'money', width: 130 },
  { prop: 'status', label: '状态', type: 'tag', width: 100, tagMap: { 待结算: 'warning', 复核中: 'primary', 已结算: 'success' } }
]
const formFields = [
  { prop: 'billNo', label: '账单号' },
  { prop: 'supplierName', label: '卖家' },
  { prop: 'period', label: '账期', type: 'select', options: filters[0].options },
  { prop: 'payable', label: '应结金额', type: 'number' },
  { prop: 'commission', label: '平台佣金', type: 'number' },
  { prop: 'status', label: '状态', type: 'select', options: filters[1].options, defaultValue: '待结算' }
]
</script>
