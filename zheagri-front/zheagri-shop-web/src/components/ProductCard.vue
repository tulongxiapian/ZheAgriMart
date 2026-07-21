<template>
  <article class="product-card">
    <RouterLink :to="'/products/' + product.id" class="product-image-link">
      <img
        v-if="showImage"
        :src="product.image"
        :alt="product.productName"
        referrerpolicy="no-referrer"
        loading="lazy"
        @error="imageFailed = true"
      />
      <div v-else class="product-image-empty">暂无图片</div>
      <span class="origin-pill">
        <el-icon><Location /></el-icon>
        {{ product.origin || '浙江产地' }}
      </span>
    </RouterLink>
    <div class="product-body">
      <div class="product-title-row">
        <h3>{{ product.productName }}</h3>
        <el-tag size="small" effect="plain">{{ product.category }}</el-tag>
      </div>
      <p>{{ product.description }}</p>
      <div class="tag-row">
        <span v-for="tag in product.tags || []" :key="tag">{{ tag }}</span>
      </div>
      <div class="product-meta">
        <strong>￥{{ product.price }}</strong>
        <small>/ {{ product.unit }}</small>
        <span>已售 {{ product.sold || 0 }}</span>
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
import { computed, ref, watch } from 'vue'
import { useCartStore } from '@/stores/cart'

const props = defineProps({
  product: {
    type: Object,
    required: true
  }
})

const cart = useCartStore()
const imageFailed = ref(false)
const showImage = computed(() => Boolean(props.product.image) && !imageFailed.value)

watch(() => props.product.image, () => {
  imageFailed.value = false
})
</script>