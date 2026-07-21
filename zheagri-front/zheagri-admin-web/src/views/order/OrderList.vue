<template>
  <CrudTablePage
    service-name="order"
    title="订单管理"
    eyebrow="交易履约"
    keyword-placeholder="订单号 / 买家 / 商品"
    :filters="filters"
    :columns="columns"
    :form-fields="formFields"
  />
</template>

<script setup>
import CrudTablePage from '@/components/CrudTablePage.vue'

const statusOptions = ['待付款', '待发货', '配送中', '已完成'].map((value) => ({ label: value, value }))
const filters = [
  { prop: 'orderStatus', label: '订单状态', type: 'select', options: statusOptions },
  { prop: 'payStatus', label: '支付状态', type: 'select', options: ['已支付', '待支付'].map((value) => ({ label: value, value })) }
]
const columns = [
  { prop: 'orderNo', label: '订单编号', minWidth: 170 },
  { prop: 'buyer', label: '买家', minWidth: 150 },
  { prop: 'product', label: '商品', minWidth: 180 },
  { prop: 'amount', label: '订单金额', type: 'money', width: 130 },
  { prop: 'payStatus', label: '支付状态', type: 'tag', width: 110, tagMap: { 已支付: 'success', 待支付: 'warning' } },
  { prop: 'orderStatus', label: '订单状态', type: 'tag', width: 110, tagMap: { 已完成: 'success', 配送中: 'primary', 待发货: 'warning', 待付款: 'info' } },
  { prop: 'createTime', label: '下单时间', minWidth: 160 }
]
const formFields = [
  { prop: 'orderNo', label: '订单编号' },
  { prop: 'buyer', label: '买家' },
  { prop: 'product', label: '商品' },
  { prop: 'amount', label: '订单金额', type: 'number' },
  { prop: 'payStatus', label: '支付状态', type: 'select', options: filters[1].options, defaultValue: '待支付' },
  { prop: 'orderStatus', label: '订单状态', type: 'select', options: statusOptions, defaultValue: '待付款' },
  { prop: 'createTime', label: '下单时间' }
]
</script>
