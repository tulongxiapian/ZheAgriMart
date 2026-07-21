<template>
  <CrudTablePage
    service-name="trace"
    title="溯源管理"
    eyebrow="质量溯源"
    keyword-placeholder="溯源码 / 商品 / 批次"
    :filters="filters"
    :columns="columns"
    :form-fields="formFields"
  />
</template>

<script setup>
import CrudTablePage from '@/components/CrudTablePage.vue'

const filters = [
  { prop: 'checkStatus', label: '检测状态', type: 'select', options: ['已检测', '待复核'].map((value) => ({ label: value, value })) },
  { prop: 'status', label: '溯源状态', type: 'select', options: ['可追溯', '待完善'].map((value) => ({ label: value, value })) }
]
const columns = [
  { prop: 'traceCode', label: '溯源码', minWidth: 190 },
  { prop: 'productName', label: '商品名称', minWidth: 170 },
  { prop: 'origin', label: '产地', width: 130 },
  { prop: 'batchNo', label: '批次号', width: 130 },
  { prop: 'checkStatus', label: '检测状态', type: 'tag', width: 110, tagMap: { 已检测: 'success', 待复核: 'warning' } },
  { prop: 'status', label: '溯源状态', type: 'tag', width: 110, tagMap: { 可追溯: 'success', 待完善: 'info' } }
]
const formFields = [
  { prop: 'traceCode', label: '溯源码' },
  { prop: 'productName', label: '商品名称' },
  { prop: 'origin', label: '产地' },
  { prop: 'batchNo', label: '批次号' },
  { prop: 'checkStatus', label: '检测状态', type: 'select', options: filters[0].options },
  { prop: 'status', label: '溯源状态', type: 'select', options: filters[1].options, defaultValue: '可追溯' }
]
</script>
