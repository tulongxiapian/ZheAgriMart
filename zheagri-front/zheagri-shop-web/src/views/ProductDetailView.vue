<template>
  <section v-if="product" class="detail-layout">
    <div class="detail-gallery">
      <img :src="product.image" :alt="product.productName" referrerpolicy="no-referrer" />
    </div>
    <section class="detail-info">
      <el-tag type="success">{{ product.category }}</el-tag>
      <h1>{{ product.productName }}</h1>
      <p>{{ product.description }}</p>
      <div class="detail-price">
        <strong>￥{{ product.price }}</strong>
        <span>市场价 ￥{{ product.marketPrice }}</span>
      </div>
      <div class="detail-grid">
        <div>
          <span>产地</span>
          <strong>{{ product.origin }}</strong>
        </div>
        <div>
          <span>卖家</span>
          <strong>{{ product.sellerName }}</strong>
        </div>
        <div>
          <span>库存</span>
          <strong>{{ product.stock }} {{ product.unit }}</strong>
        </div>
        <div>
          <span>评分</span>
          <strong>{{ averageReviewScore }}</strong>
        </div>
      </div>
      <div class="trust-strip">
        <div>
          <el-icon><DocumentChecked /></el-icon>
          <span>认证</span>
          <strong>{{ certificationCount ? certificationCount + '项' : '待完善' }}</strong>
        </div>
        <div>
          <el-icon><StarFilled /></el-icon>
          <span>评价</span>
          <strong>{{ reviewCount ? reviewCount + '条' : '待积累' }}</strong>
        </div>
        <div>
          <el-icon><Link /></el-icon>
          <span>可信度</span>
          <strong>{{ trustSummary.evidenceLevel || '待完善' }}</strong>
        </div>
      </div>
      <div class="tag-row">
        <span v-for="tag in product.tags" :key="tag">{{ tag }}</span>
      </div>
      <ul class="spec-list">
        <li v-for="spec in product.specs" :key="spec">{{ spec }}</li>
      </ul>
      <div class="buy-row">
        <el-input-number v-model="quantity" :min="1" :max="99" />
        <el-button type="primary" size="large" @click="addToCart">
          <el-icon><ShoppingCart /></el-icon>
          加入购物车
        </el-button>
        <el-button size="large" @click="buyNow">立即购买</el-button>
      </div>
    </section>
  </section>

  <section v-if="product" class="trace-preview section-shell">
    <div class="section-heading">
      <span>Traceability</span>
      <h2>批次溯源</h2>
      <RouterLink :to="traceRoute">查看完整溯源</RouterLink>
    </div>
    <el-steps :active="traceNodes.length" finish-status="success" align-center>
      <el-step v-for="node in traceNodes" :key="node.title" :title="node.title" :description="node.desc" />
    </el-steps>
    <div class="trace-share-line">
      <div>
        <span>批次链接</span>
        <strong>{{ traceCode || '待生成' }}</strong>
      </div>
      <el-button :disabled="!traceCode" @click="copyTraceUrl">
        <el-icon><CopyDocument /></el-icon>
        复制链接
      </el-button>
    </div>
  </section>

  <section v-if="product" class="trust-evidence section-shell">
    <div class="section-heading">
      <span>Trust Evidence</span>
      <h2>质量凭证与真实评价</h2>
    </div>
    <div class="evidence-grid">
      <article class="evidence-panel">
        <div class="panel-title">
          <el-icon><DocumentChecked /></el-icon>
          <div>
            <span>Quality Certificates</span>
            <h3>商品认证</h3>
          </div>
        </div>
        <div v-if="certifications.length" class="cert-list">
          <article v-for="cert in certifications" :key="cert.certId || cert.certNo" class="cert-item">
            <div class="cert-main">
              <strong>{{ cert.certName }}</strong>
              <span>{{ cert.issueOrg }}</span>
            </div>
            <div class="cert-meta">
              <span>编号 {{ cert.certNo || '-' }}</span>
              <span>{{ formatDate(cert.issueDate) }} 至 {{ formatDate(cert.expireDate) }}</span>
            </div>
          </article>
        </div>
        <el-empty v-else description="暂无认证资料" :image-size="80" />
      </article>

      <article class="evidence-panel">
        <div class="panel-title">
          <el-icon><ChatDotRound /></el-icon>
          <div>
            <span>Customer Reviews</span>
            <h3>买家评价</h3>
          </div>
        </div>
        <div v-if="reviews.length" class="review-list">
          <article v-for="review in reviews" :key="review.reviewId" class="review-item">
            <div class="review-head">
              <strong>{{ review.reviewerName }}</strong>
              <el-rate :model-value="Number(review.score || 0)" disabled size="small" />
            </div>
            <p>{{ review.content }}</p>
            <span>{{ formatDate(review.createTime) }}</span>
          </article>
        </div>
        <el-empty v-else description="暂无评价" :image-size="80" />
      </article>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { fetchProductDetail } from '@/api/shop'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const cart = useCartStore()
const product = ref(null)
const certifications = ref([])
const reviews = ref([])
const traceBatch = ref(null)
const trustSummary = ref({})
const quantity = ref(1)

const certificationCount = computed(() => trustSummary.value.certificationCount ?? certifications.value.length)
const reviewCount = computed(() => trustSummary.value.reviewCount ?? reviews.value.length)
const averageReviewScore = computed(() => trustSummary.value.averageScore || product.value?.rating || '-')
const traceCode = computed(() => trustSummary.value.traceCode || traceBatch.value?.traceCode || product.value?.traceCode)
const tracePath = computed(() => trustSummary.value.tracePath || traceBatch.value?.tracePath || product.value?.tracePath || '')
const traceNodes = computed(() => {
  const nodes = traceBatch.value?.nodes
  if (Array.isArray(nodes) && nodes.length) {
    return nodes
  }
  return [
    { title: '产地采收', desc: product.value?.origin || '浙江产地' },
    { title: '平台检测', desc: '质量检测合格' },
    { title: '仓配发运', desc: product.value?.sellerName || '卖家发运' }
  ]
})

const traceRoute = computed(() => {
  if (traceCode.value) {
    return { path: '/trace', query: { code: traceCode.value } }
  }
  return { path: '/trace' }
})

const traceUrl = computed(() => {
  if (typeof window === 'undefined') {
    return tracePath.value
  }
  return new URL(tracePath.value || '/trace', window.location.origin).href
})

function addToCart() {
  cart.add(product.value, quantity.value)
}

function buyNow() {
  if (cart.add(product.value, quantity.value)) {
    router.push('/checkout')
  }
}

function formatDate(value) {
  return value ? String(value).slice(0, 10) : '-'
}

async function writeClipboard(text) {
  if (navigator.clipboard?.writeText) {
    await navigator.clipboard.writeText(text)
    return
  }
  const input = document.createElement('textarea')
  input.value = text
  input.setAttribute('readonly', '')
  input.style.position = 'fixed'
  input.style.opacity = '0'
  document.body.appendChild(input)
  input.select()
  document.execCommand('copy')
  document.body.removeChild(input)
}

async function copyTraceUrl() {
  if (!traceCode.value) {
    return
  }
  try {
    await writeClipboard(traceUrl.value)
    ElMessage.success('溯源链接已复制')
  } catch {
    ElMessage.warning('复制失败，请手动复制')
  }
}

onMounted(async () => {
  const detail = await fetchProductDetail(route.params.id)
  product.value = detail.product
  certifications.value = detail.certifications || []
  reviews.value = detail.reviews || []
  traceBatch.value = detail.traceBatch || null
  trustSummary.value = detail.trustSummary || {}
})
</script>
