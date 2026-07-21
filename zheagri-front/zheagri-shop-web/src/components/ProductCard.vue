<template>
  <article class="product-card">
    <RouterLink :to="'/products/' + product.id" class="product-image-link">
      <img :src="product.image" :alt="product.productName" referrerpolicy="no-referrer" loading="lazy" />
      <span class="origin-pill">
        <el-icon><Location /></el-icon>
        {{ product.origin }}
      </span>
    </RouterLink>
    <div class="product-body">
      <div class="product-title-row">
        <h3>{{ product.productName }}</h3>
        <el-tag size="small" effect="plain">{{ product.category }}</el-tag>
      </div>
      <p>{{ product.description }}</p>
      <div class="tag-row">
        <span v-for="tag in product.tags" :key="tag">{{ tag }}</span>
      </div>
      <div class="product-meta">
        <strong>￥{{ product.price }}</strong>
        <small>/ {{ product.unit }}</small>
        <span>已售 {{ product.sold }}</span>
      </div>
      <div class="product-actions">
        <RouterLink :to="'/products/' + product.id">
          <el-button>
            详情
            <el-icon class="el-icon--right"><ArrowRight /></el-icon>
          </el-button>
        </RouterLink>
        <el-button type="primary" @click="cart.add(product)">
          <el-icon><ShoppingCart /></el-icon>
          加入购物车
        </el-button>
      </div>
    </div>
  </article>
</template>

<script setup>
import { useCartStore } from '@/stores/cart'

defineProps({
  product: {
    type: Object,
    required: true
  }
})

const cart = useCartStore()
</script>
