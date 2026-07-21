<template>
  <CrudTablePage
    service-name="logistics"
    title="物流配送"
    eyebrow="交易履约"
    keyword-placeholder="配送单 / 订单号 / 承运商"
    :filters="filters"
    :columns="columns"
    :form-fields="formFields"
  />
</template>

<script setup>
import CrudTablePage from '@/components/CrudTablePage.vue'

const filters = [
  { prop: 'carrier', label: '承运商', type: 'select', options: ['顺丰冷链', '京东物流', '中通快运'].map((value) => ({ label: value, value })) },
  { prop: 'status', label: '状态', type: 'select', options: ['待揽收', '运输中', '已签收'].map((value) => ({ label: value, value })) }
]
const columns = [
  { prop: 'deliveryNo', label: '配送单号', minWidth: 170 },
  { prop: 'carrier', label: '承运商', width: 120 },
  { prop: 'orderNo', label: '订单编号', minWidth: 170 },
  { prop: 'from', label: '发货地', width: 110 },
  { prop: 'to', label: '目的地', width: 100 },
  { prop: 'status', label: '状态', type: 'tag', width: 100, tagMap: { 待揽收: 'warning', 运输中: 'primary', 已签收: 'success' } },
  { prop: 'updateTime', label: '更新时间', minWidth: 160 }
]
const formFields = [
  { prop: 'deliveryNo', label: '配送单号' },
  { prop: 'carrier', label: '承运商', type: 'select', options: filters[0].options },
  { prop: 'orderNo', label: '订单编号' },
  { prop: 'from', label: '发货地' },
  { prop: 'to', label: '目的地' },
  { prop: 'status', label: '状态', type: 'select', options: filters[1].options, defaultValue: '待揽收' },
  { prop: 'updateTime', label: '更新时间' }
]
</script>
