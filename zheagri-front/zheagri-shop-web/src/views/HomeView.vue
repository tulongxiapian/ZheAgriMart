<template>
  <section class="hero" :style="{ backgroundImage: 'linear-gradient(90deg, rgba(13, 45, 33, 0.86), rgba(13, 45, 33, 0.34)), url(' + imageAssets.hero + ')' }">
    <div class="hero-content">
      <span class="eyebrow">浙江产地直供</span>
      <h1>浙里优农</h1>
      <p>把仙居杨梅、安吉白茶、临安山核桃、常山胡柚等浙江特色农产品，从产地、仓配、溯源到订单履约连成一条清晰的销售链路。</p>
      <div class="hero-actions">
        <RouterLink to="/products">
          <el-button type="primary" size="large">
            进入商城
            <el-icon class="el-icon--right"><ArrowRight /></el-icon>
          </el-button>
        </RouterLink>
        <RouterLink to="/trace">
          <el-button size="large" plain>查看溯源</el-button>
        </RouterLink>
      </div>
    </div>
  </section>

  <section class="quick-stats">
    <div v-for="item in stats" :key="item.label">
      <strong>{{ item.value }}</strong>
      <span>{{ item.label }}</span>
    </div>
  </section>

  <section class="section-shell">
    <div class="section-heading">
      <span>Featured</span>
      <h2>浙江当季优选</h2>
      <RouterLink to="/products">全部商品 <el-icon><ArrowRight /></el-icon></RouterLink>
    </div>
    <div v-if="featured.length" class="product-grid">
      <ProductCard v-for="item in featured" :key="item.id" :product="item" />
    </div>
    <el-empty v-else description="暂无已上架商品" />
  </section>

  <section class="service-band">
    <div class="service-copy">
      <span>服务链路</span>
      <h2>从产地采收到城市餐桌</h2>
      <p>平台围绕浙江特色农产品建立商品上架、库存预警、质量溯源、订单履约、卖家结算等流程，适合零售、社区团购和企业集采。</p>
    </div>
    <div class="service-steps">
      <article v-for="step in steps" :key="step.title">
        <el-icon><component :is="step.icon" /></el-icon>
        <h3>{{ step.title }}</h3>
        <p>{{ step.desc }}</p>
      </article>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import ProductCard from '@/components/ProductCard.vue'
import { imageAssets } from '@/data/products'
import { fetchFeaturedProducts, fetchHomeSummary } from '@/api/shop'

const featured = ref([])
const stats = ref([
  { label: '覆盖城市', value: '0城' },
  { label: '在售农品', value: '0' },
  { label: '订单履约率', value: '0%' },
  { label: '溯源批次', value: '0' }
])

const steps = [
  { title: '产地优选', desc: '合作社、农场和茶场入驻审核，建立标准化商品档案。', icon: 'Location' },
  { title: '质量溯源', desc: '批次、检测、仓配节点可追踪，买家下单前即可查看。', icon: 'MapLocation' },
  { title: '冷链履约', desc: '鲜果、净菜等高时效商品按城市履约规则发运。', icon: 'Van' },
  { title: '结算协同', desc: '订单、佣金和卖家结算数据在平台统一归集。', icon: 'Tickets' }
]

function applySummary(summary) {
  stats.value = [
    { label: '覆盖城市', value: `${Number(summary.cityCount || 0)}城` },
    { label: '在售农品', value: String(Number(summary.onSaleProductCount || 0)) },
    { label: '订单履约率', value: summary.fulfillmentRate || '0%' },
    { label: '溯源批次', value: String(Number(summary.traceBatchCount || 0)) }
  ]
}

onMounted(async () => {
  const [summary, products] = await Promise.all([
    fetchHomeSummary(),
    fetchFeaturedProducts(4)
  ])
  applySummary(summary)
  featured.value = products
})
</script>