<template>
  <section class="page-hero compact-hero">
    <div>
      <span class="eyebrow">Marketplace</span>
      <h1>农品商城</h1>
      <p>按产地、品类、价格和销量快速挑选浙江特色农产品。</p>
    </div>
  </section>

  <section class="shop-layout">
    <aside class="filter-panel">
      <h2>筛选</h2>
      <el-input v-model="keyword" placeholder="搜索商品/产地/卖家" clearable>
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <div class="filter-block">
        <strong>品类</strong>
        <div class="category-chip-list" role="list" aria-label="商品品类筛选">
          <button
            v-for="item in categoryOptions"
            :key="item"
            type="button"
            class="category-chip"
            :class="{ active: category === item }"
            @click="category = item"
          >
            {{ item }}
          </button>
        </div>
      </div>
      <div class="filter-block">
        <strong>排序</strong>
        <el-radio-group v-model="sort" class="sort-group">
          <el-radio-button label="recommend">推荐</el-radio-button>
          <el-radio-button label="price">价格</el-radio-button>
          <el-radio-button label="sold">销量</el-radio-button>
        </el-radio-group>
      </div>
    </aside>

    <section class="product-results">
      <div class="result-toolbar">
        <span>共 {{ filteredProducts.length }} 件商品</span>
        <el-tag type="success" effect="plain">产地直发</el-tag>
      </div>
      <div v-if="filteredProducts.length" class="product-grid">
        <ProductCard v-for="item in filteredProducts" :key="item.id" :product="item" />
      </div>
      <el-empty v-else description="暂无符合条件的已上架商品" />
    </section>
  </section>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import ProductCard from '@/components/ProductCard.vue'
import { fetchProducts } from '@/api/shop'

const route = useRoute()
const keyword = ref(route.query.keyword || '')
const category = ref('全部')
const sort = ref('recommend')
const rows = ref([])

watch(() => route.query.keyword, (value) => {
  keyword.value = value || ''
})

const categoryOptions = computed(() => {
  const dynamic = rows.value.map((item) => item.category).filter(Boolean)
  return ['全部', ...new Set(dynamic)]
})

const filteredProducts = computed(() => {
  const text = keyword.value.trim()
  const result = rows.value.filter((item) => {
    const inCategory = category.value === '全部' || item.category === category.value
    const inKeyword = !text || [item.productName, item.origin, item.sellerName, item.category].some((field) => String(field || '').includes(text))
    return inCategory && inKeyword
  })

  if (sort.value === 'price') {
    return [...result].sort((a, b) => a.price - b.price)
  }
  if (sort.value === 'sold') {
    return [...result].sort((a, b) => b.sold - a.sold)
  }
  return result
})

onMounted(async () => {
  rows.value = await fetchProducts()
})
</script>