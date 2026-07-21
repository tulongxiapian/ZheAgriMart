<template>
  <section class="screen">
    <MobileHeader :title="session.isFarmer ? '农户工作台' : '产地好物'" />

    <section class="hero-card" :class="{ farmer: session.isFarmer }">
      <div>
        <span>{{ session.isFarmer ? statusText : '浙江产地直发' }}</span>
        <h1>{{ session.isFarmer ? farmerTitle : '把浙江好农品带回家' }}</h1>
        <p>{{ session.isFarmer ? farmerSubtitle : '精选鲜果、茶叶、粮油和时蔬。' }}</p>
      </div>
      <img :src="displayImageUrl(heroImage)" alt="浙江农产品" referrerpolicy="no-referrer" />
    </section>

    <template v-if="session.isFarmer">
      <section class="metric-grid">
        <div v-for="item in farmerStats" :key="item.label" class="metric-card">
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
        </div>
      </section>

      <section class="section-block">
        <div class="section-title">
          <h2>农户操作</h2>
        </div>
        <div class="shortcut-grid two">
          <button class="shortcut-item" @click="$router.push('/farmer')">
            <van-icon name="shop-collect-o" />
            <span>农户中心</span>
          </button>
          <button class="shortcut-item" :disabled="!session.canPublish" @click="$router.push('/farmer/publish')">
            <van-icon name="plus" />
            <span>发布农产品</span>
          </button>
        </div>
      </section>
    </template>

    <template v-else>
      <section class="category-row">
        <button v-for="item in categories" :key="item" @click="goCategory(item)">
          <van-icon :name="item.icon" />
          <span>{{ item.label }}</span>
        </button>
      </section>

      <section class="section-block">
        <div class="section-title">
          <h2>今日推荐</h2>
          <van-button size="small" round type="primary" plain @click="$router.push('/market')">全部</van-button>
        </div>
        <div class="product-scroll">
          <article v-for="item in products" :key="item.id" class="mini-product" @click="$router.push('/market')">
            <img :src="displayImageUrl(item.image)" :alt="item.productName" referrerpolicy="no-referrer" />
            <h3>{{ item.productName }}</h3>
            <p>{{ item.origin }}</p>
            <strong>¥{{ item.price }}</strong>
          </article>
        </div>
      </section>
    </template>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import MobileHeader from '@/components/MobileHeader.vue'
import { displayImageUrl, getFarmerDashboard, listMarketplaceProducts } from '@/api/mobile'
import { useSessionStore } from '@/stores/session'

const router = useRouter()
const session = useSessionStore()
const products = ref([])
const dashboard = ref({ productCount: 0, pendingProductCount: 0, orderCount: 0, salesAmount: 0 })
const heroImage = 'https://upload.wikimedia.org/wikipedia/commons/6/6f/Longjing_Tea_field%2C_Dragon_Well_area%2C_Meijiawu_China.jpg'

const categories = [
  { label: '鲜果', icon: 'flower-o' },
  { label: '茶叶', icon: 'hot-o' },
  { label: '粮油', icon: 'bag-o' },
  { label: '蔬菜', icon: 'goods-collect-o' }
]

const statusText = computed(() => {
  if (session.farmerAuditStatus === 'APPROVED') return '审核已通过'
  if (session.farmerAuditStatus === 'REJECTED') return '审核已驳回'
  return '后台审核中'
})

const farmerTitle = computed(() => session.profile.supplierName || '农户入驻申请')
const farmerSubtitle = computed(() => {
  if (session.farmerAuditStatus === 'APPROVED') return '可以发布农产品并查看售卖订单。'
  if (session.farmerAuditStatus === 'REJECTED') return '请根据审核意见重新提交入驻信息。'
  return '审核通过后即可发布售卖农产品。'
})

const farmerStats = computed(() => [
  { label: '商品', value: dashboard.value.productCount },
  { label: '待审', value: dashboard.value.pendingProductCount },
  { label: '订单', value: dashboard.value.orderCount },
  { label: '销售额', value: '¥' + Number(dashboard.value.salesAmount || 0).toLocaleString('zh-CN') }
])

function goCategory(category) {
  router.push({ path: '/market', query: { category: category.label } })
}

onMounted(async () => {
  if (session.isFarmer) {
    dashboard.value = await getFarmerDashboard(session.profile)
  } else {
    products.value = (await listMarketplaceProducts()).slice(0, 4)
  }
})
</script>
