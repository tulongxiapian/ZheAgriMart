<template>
  <section class="screen">
    <MobileHeader title="农户中心" />

    <section v-if="!session.isFarmer" class="empty-state-card">
      <van-icon name="shop-o" />
      <h2>申请农户身份</h2>
      <p>提交入驻资料后，由后台管理系统审核。</p>
      <van-button round type="primary" @click="$router.push('/register')">去申请</van-button>
    </section>

    <template v-else>
      <section class="farmer-profile">
        <StatusPill :value="session.farmerAuditStatus || 'PENDING'" />
        <h2>{{ session.profile.supplierName || session.profile.name }}</h2>
        <p>{{ session.profile.city || '浙江' }} · {{ session.profile.mainProducts || '浙江特色农产品' }}</p>
        <div class="profile-meta">
          <span>电话：{{ session.profile.phone || '-' }}</span>
          <span>地址：{{ session.profile.address || '-' }}</span>
        </div>
      </section>

      <section class="metric-grid">
        <div v-for="item in stats" :key="item.label" class="metric-card">
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
        </div>
      </section>

      <section class="section-block">
        <div class="section-title">
          <h2>我的农产品</h2>
          <van-button size="small" round type="primary" :disabled="!session.canPublish" @click="$router.push('/farmer/publish')">发布</van-button>
        </div>
        <article v-for="item in products" :key="item.id" class="farmer-product-row">
          <img :src="displayImageUrl(item.image)" :alt="item.productName" referrerpolicy="no-referrer" />
          <div>
            <h3>{{ item.productName }}</h3>
            <p>{{ item.origin }} · {{ item.category }}</p>
            <strong>¥{{ item.price }}</strong>
          </div>
          <div class="farmer-product-action">
            <StatusPill :value="item.status === '下架' ? item.status : (item.auditStatus || item.status)" />
            <van-button size="mini" round plain type="primary" @click="$router.push('/farmer/product/' + item.id + '/edit')">修改</van-button>
            <van-button
              v-if="item.status !== '下架'"
              size="mini"
              round
              plain
              type="danger"
              :loading="actionLoading === item.id"
              @click="offShelf(item)"
            >下架</van-button>
          </div>
        </article>
        <van-empty v-if="!products.length" description="暂无发布记录" />
      </section>
    </template>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { showToast } from 'vant'
import MobileHeader from '@/components/MobileHeader.vue'
import StatusPill from '@/components/StatusPill.vue'
import { displayImageUrl, getFarmerDashboard, listFarmerProducts, offShelfFarmerProduct } from '@/api/mobile'
import { useSessionStore } from '@/stores/session'

const session = useSessionStore()
const dashboard = ref({ productCount: 0, pendingProductCount: 0, orderCount: 0, salesAmount: 0 })
const products = ref([])
const actionLoading = ref('')

const stats = computed(() => [
  { label: '商品', value: dashboard.value.productCount },
  { label: '待审', value: dashboard.value.pendingProductCount },
  { label: '订单', value: dashboard.value.orderCount },
  { label: '销售额', value: '¥' + Number(dashboard.value.salesAmount || 0).toLocaleString('zh-CN') }
])

async function loadFarmerData() {
  dashboard.value = await getFarmerDashboard(session.profile)
  products.value = await listFarmerProducts(session.profile)
}

async function offShelf(item) {
  actionLoading.value = item.id
  try {
    const saved = await offShelfFarmerProduct(session.profile, item.id)
    if (saved?.backendSaved === false) {
      showToast(saved?.errorMessage || "下架失败，请检查商品服务")
      return
    }
    showToast("商品已下架")
    await loadFarmerData()
  } finally {
    actionLoading.value = ''
  }
}

onMounted(async () => {
  if (session.isFarmer) {
    await loadFarmerData()
  }
})
</script>
