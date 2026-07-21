<template>
  <van-tag round :type="type">{{ label }}</van-tag>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  value: { type: String, required: true }
})

const label = computed(() => {
  const map = {
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已驳回'
  }
  return map[props.value] || props.value
})

const type = computed(() => {
  const value = label.value
  if (['正常', '上架', '已支付', '已完成', '已通过', '已签收', '待发货'].includes(value)) return 'success'
  if (['待付款', '待支付', '预警', '待审核', '审核中', '待处理'].includes(value)) return 'warning'
  if (['配送中', '运输中', '进行中'].includes(value)) return 'primary'
  if (['已驳回', '已取消', '下架'].includes(value)) return 'danger'
  return 'default'
})
</script>
