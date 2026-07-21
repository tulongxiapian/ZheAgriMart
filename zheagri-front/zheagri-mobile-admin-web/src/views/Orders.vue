<template>
  <section class="screen">
    <MobileHeader :title="session.isFarmer ? '售卖订单' : '我的订单'" />

    <van-search v-model="keyword" :placeholder="session.isFarmer ? '搜索买家 / 商品' : '搜索订单 / 商品 / 农户'" shape="round" />
    <van-dropdown-menu>
      <van-dropdown-item v-model="status" :options="statusOptions" />
    </van-dropdown-menu>

    <RecordCard
      v-for="item in filteredRows"
      :key="item.id"
      :title="item.productName || item.product"
      :subtitle="item.orderNo"
      :status="item.orderStatus"
      :fields="fieldsOf(item)"
    >
      <template #actions>
        <van-button v-if="!session.isFarmer && item.orderStatus === '待付款'" size="small" round type="primary" @click="changeStatus(item, '待发货')">支付</van-button>
        <van-button v-if="!session.isFarmer && item.orderStatus === '配送中'" size="small" round type="success" @click="changeStatus(item, '已完成')">确认收货</van-button>
        <van-button v-if="session.isFarmer && item.orderStatus === '待发货'" size="small" round type="primary" @click="changeStatus(item, '配送中')">发货</van-button>
      </template>
    </RecordCard>

    <van-empty v-if="!filteredRows.length" :description="session.isFarmer ? '暂无售卖订单' : '暂无购买订单'" />
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { showToast } from 'vant'
import MobileHeader from '@/components/MobileHeader.vue'
import RecordCard from '@/components/RecordCard.vue'
import { listMyOrders, updateOrderStatus } from '@/api/mobile'
import { useSessionStore } from '@/stores/session'

const session = useSessionStore()
const rows = ref([])
const keyword = ref('')
const status = ref('')
const statusOptions = [
  { text: '全部状态', value: '' },
  { text: '待付款', value: '待付款' },
  { text: '待发货', value: '待发货' },
  { text: '配送中', value: '配送中' },
  { text: '已完成', value: '已完成' }
]

const filteredRows = computed(() => {
  const text = keyword.value.trim()
  return rows.value.filter((item) => {
    const matchedStatus = !status.value || item.orderStatus === status.value
    const matchedText = !text || Object.values(item).some((value) => String(value).includes(text))
    return matchedStatus && matchedText
  })
})

function fieldsOf(item) {
  if (session.isFarmer) {
    return [
      { label: '买家', value: item.buyerName || '-' },
      { label: '金额', value: '¥' + Number(item.amount || 0).toLocaleString('zh-CN') },
      { label: '数量', value: item.quantity || 1 },
      { label: '时间', value: item.createTime || '-' }
    ]
  }
  return [
    { label: '农户', value: item.sellerName || '-' },
    { label: '金额', value: '¥' + Number(item.amount || 0).toLocaleString('zh-CN') },
    { label: '支付', value: item.payStatus || '-' },
    { label: '时间', value: item.createTime || '-' }
  ]
}

async function changeStatus(item, nextStatus) {
  await updateOrderStatus(item.id, nextStatus)
  item.orderStatus = nextStatus
  if (nextStatus === '待发货') item.payStatus = '已支付'
  showToast('订单状态已更新')
}

onMounted(async () => {
  rows.value = await listMyOrders(session.profile)
})
</script>
