<template>
  <CrudTablePage
    service-name="marketing"
    title="营销活动"
    eyebrow="经营增长"
    keyword-placeholder="活动名称 / 渠道"
    :filters="filters"
    :columns="columns"
    :form-fields="formFields"
  />
</template>

<script setup>
import CrudTablePage from '@/components/CrudTablePage.vue'

const filters = [
  { prop: 'channel', label: '渠道', type: 'select', options: ['后台商城', '移动端', '直播渠道'].map((value) => ({ label: value, value })) },
  { prop: 'status', label: '状态', type: 'select', options: ['待开始', '进行中', '已结束'].map((value) => ({ label: value, value })) }
]
const columns = [
  { prop: 'activityName', label: '活动名称', minWidth: 180 },
  { prop: 'channel', label: '渠道', width: 120 },
  { prop: 'budget', label: '预算', type: 'money', width: 130 },
  { prop: 'startTime', label: '开始时间', width: 120 },
  { prop: 'endTime', label: '结束时间', width: 120 },
  { prop: 'status', label: '状态', type: 'tag', width: 100, tagMap: { 待开始: 'info', 进行中: 'success', 已结束: 'warning' } }
]
const formFields = [
  { prop: 'activityName', label: '活动名称' },
  { prop: 'channel', label: '渠道', type: 'select', options: filters[0].options },
  { prop: 'budget', label: '预算', type: 'number' },
  { prop: 'startTime', label: '开始时间', type: 'date' },
  { prop: 'endTime', label: '结束时间', type: 'date' },
  { prop: 'status', label: '状态', type: 'select', options: filters[1].options, defaultValue: '待开始' }
]
</script>
