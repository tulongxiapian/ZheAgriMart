<template>
  <section class="page-hero compact-hero">
    <div>
      <span class="eyebrow">Sellers</span>
      <h1>合作农户与商家</h1>
      <p>展示浙江本地合作社、农场、茶场等卖家，让采购方建立信任。</p>
    </div>
  </section>

  <section class="seller-grid">
    <article v-for="seller in rows" :key="seller.id" class="seller-card">
      <img :src="seller.image" :alt="seller.supplierName" referrerpolicy="no-referrer" />
      <div class="seller-body">
        <el-tag type="success">{{ seller.level }}</el-tag>
        <h2>{{ seller.supplierName }}</h2>
        <p>
          <el-icon><Location /></el-icon>
          {{ seller.city }}
        </p>
        <div class="seller-metrics">
          <div>
            <strong>{{ seller.score }}</strong>
            <span>服务评分</span>
          </div>
          <div>
            <strong>{{ seller.productCount }}</strong>
            <span>在售商品</span>
          </div>
        </div>
        <div class="tag-row">
          <span v-for="item in seller.highlights" :key="item">{{ item }}</span>
        </div>
        <div class="seller-contact">
          <span>
            <el-icon><UserFilled /></el-icon>
            {{ seller.contact }}
          </span>
          <span>
            <el-icon><Phone /></el-icon>
            {{ seller.phone }}
          </span>
        </div>
      </div>
    </article>
  </section>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { sellers } from '@/data/products'
import { fetchSellers } from '@/api/shop'

const rows = ref(sellers)

onMounted(async () => {
  rows.value = await fetchSellers()
})
</script>
