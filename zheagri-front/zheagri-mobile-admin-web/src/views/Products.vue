<template>
  <section class="screen">
    <MobileHeader title="农产品选购" />

    <van-search v-model="keyword" placeholder="搜索商品、产地、农户" shape="round" />
    <div class="chip-row">
      <button v-for="item in categoryOptions" :key="item" :class="{ active: category === item }" @click="category = item">{{ item }}</button>
    </div>

    <section class="product-list">
      <article v-for="item in filteredRows" :key="item.id" class="product-card">
        <img :src="displayImageUrl(item.image)" :alt="item.productName" referrerpolicy="no-referrer" />
        <div class="product-body">
          <div class="product-title">
            <h3>{{ item.productName }}</h3>
            <StatusPill :value="item.status" />
          </div>
          <p>{{ item.origin }} · {{ item.sellerName }}</p>
          <div class="tag-line">
            <span v-for="tag in item.tags.slice(0, 3)" :key="tag">{{ tag }}</span>
          </div>
          <div class="buy-line">
            <strong>¥{{ item.price }}</strong>
            <small>{{ item.unit }} · 库存 {{ item.stock }}</small>
          </div>
          <van-button size="small" round type="primary" @click="buy(item)">立即下单</van-button>
        </div>
      </article>
    </section>

    <van-empty v-if="!filteredRows.length" description="暂无匹配商品" />
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import MobileHeader from '@/components/MobileHeader.vue'
import StatusPill from '@/components/StatusPill.vue'
import { categories } from '@/mock/mobile'
import { createOrder, displayImageUrl, listMarketplaceProducts } from '@/api/mobile'
import { useSessionStore } from '@/stores/session'

const route = useRoute()
const router = useRouter()
const session = useSessionStore()
const rows = ref([])
const keyword = ref('')
const category = ref(route.query.category || '全部')
const categoryOptions = categories

const filteredRows = computed(() => {
  const text = keyword.value.trim()
  return rows.value.filter((item) => {
    const matchedCategory = category.value === '全部' || item.category === category.value
    const matchedText = !text || [item.productName, item.origin, item.sellerName, item.category].some((value) => String(value).includes(text))
    return matchedCategory && matchedText
  })
})

async function buy(item) {
  await createOrder(item, session.profile, 1)
  showToast('订单已创建')
  router.push('/orders')
}

onMounted(async () => {
  rows.value = await listMarketplaceProducts()
})
</script>
