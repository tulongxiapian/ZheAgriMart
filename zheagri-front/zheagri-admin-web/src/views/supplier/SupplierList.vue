<template>
  <CrudTablePage
    service-name="supplier"
    title="卖家管理"
    eyebrow="经营增长"
    keyword-placeholder="卖家名称 / 城市 / 联系人"
    :filters="filters"
    :columns="columns"
    :form-fields="formFields"
  />
</template>

<script setup>
import CrudTablePage from '@/components/CrudTablePage.vue'

const filters = [
  { prop: 'level', label: '等级', type: 'select', options: ['核心', '成长'].map((value) => ({ label: value, value })) },
  { prop: 'status', label: '状态', type: 'select', options: ['正常', '待审核'].map((value) => ({ label: value, value })) }
]
const columns = [
  { prop: 'supplierName', label: '卖家名称', minWidth: 180 },
  { prop: 'city', label: '城市', width: 100 },
  { prop: 'contact', label: '联系人', width: 120 },
  { prop: 'phone', label: '联系电话', minWidth: 140 },
  { prop: 'level', label: '等级', type: 'tag', width: 100, tagMap: { 核心: 'success', 成长: 'primary' } },
  { prop: 'status', label: '状态', type: 'tag', width: 100, tagMap: { 正常: 'success', 待审核: 'warning' } }
]
const formFields = [
  { prop: 'supplierName', label: '卖家名称' },
  { prop: 'city', label: '城市' },
  { prop: 'contact', label: '联系人' },
  { prop: 'phone', label: '联系电话' },
  { prop: 'level', label: '等级', type: 'select', options: filters[0].options, defaultValue: '成长' },
  { prop: 'status', label: '状态', type: 'select', options: filters[1].options, defaultValue: '待审核' }
]
</script>
