<template>
  <section class="page-hero compact-hero">
    <div>
      <span class="eyebrow">Farmer Center</span>
      <h1>农户中心</h1>
      <p>查看入驻状态、管理已发布的农产品，并继续补充新的商品。</p>
    </div>
  </section>

  <section v-if="!farmer.isFarmer" class="farmer-entry">
    <h2>还没有农户身份</h2>
    <p>先完成农户入驻，再发布售卖农产品。</p>
    <RouterLink to="/farmer/register">
      <el-button type="primary" size="large">立即入驻</el-button>
    </RouterLink>
  </section>

  <section v-else class="farmer-center-layout">
    <aside class="farmer-profile-card">
      <el-tag type="warning">{{ farmer.profile.auditStatus }}</el-tag>
      <h2>{{ farmer.profile.supplierName }}</h2>
      <p>{{ farmer.profile.city }}{{ farmer.profile.district }} · {{ farmer.profile.farmerName }}</p>
      <div class="profile-lines">
        <span>主营：{{ farmer.profile.mainProducts }}</span>
        <span>规模：{{ farmer.profile.farmScale || '-' }}</span>
        <span>电话：{{ farmer.profile.phone }}</span>
        <span>地址：{{ farmer.profile.address }}</span>
      </div>
      <RouterLink to="/farmer/products/new">
        <el-button type="primary" size="large">
          <el-icon><Plus /></el-icon>
          发布农产品
        </el-button>
      </RouterLink>
    </aside>

    <section class="farmer-products">
      <div class="section-heading small-heading">
        <div>
          <span>Products</span>
          <h2>我的农产品</h2>
        </div>
        <RouterLink to="/products">查看商城</RouterLink>
      </div>

      <div class="farmer-product-list">
        <article v-for="item in farmer.products" :key="item.id" class="farmer-product-row">
          <img :src="item.image" :alt="item.productName" referrerpolicy="no-referrer" />
          <div>
            <h3>{{ item.productName }}</h3>
            <p>{{ item.origin }} · {{ item.category }} · {{ item.unit }}</p>
            <div class="tag-row">
              <span>{{ item.auditStatus || '待审核' }}</span>
              <span>{{ item.status || '上架' }}</span>
            </div>
          </div>
          <strong>￥{{ item.price }}</strong>
          <span>库存 {{ item.stock }}</span>
        </article>
      </div>

      <el-empty v-if="farmer.products.length === 0" description="还没有发布农产品">
        <RouterLink to="/farmer/products/new">
          <el-button type="primary">去发布</el-button>
        </RouterLink>
      </el-empty>
    </section>
  </section>
</template>

<script setup>
import { onMounted } from 'vue'
import { useFarmerStore } from '@/stores/farmer'

const farmer = useFarmerStore()

onMounted(() => {
  farmer.loadProducts()
})
</script>
