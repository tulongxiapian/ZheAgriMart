<template>
  <section class="screen">
    <MobileHeader title="修改农产品" back />

    <section v-if="!session.canPublish" class="empty-state-card">
      <van-icon name="underway-o" />
      <h2>暂不可修改</h2>
      <p>农户入驻审核通过后可以修改已发布的农产品。</p>
      <van-button round type="primary" @click="$router.push('/farmer')">查看审核状态</van-button>
    </section>

    <van-form v-else class="form-card" @submit="submit">
      <van-cell-group inset>
        <van-field v-model="form.productName" label="商品名称" placeholder="请输入商品名称" :rules="rules.required" />
        <van-field v-model="form.category" label="品类" placeholder="鲜果 / 茶叶 / 粮油" :rules="rules.required" />
        <van-field v-model="form.origin" label="产地" placeholder="请输入产地" />
        <van-field v-model="form.price" label="售价" type="number" placeholder="请输入售价" :rules="rules.required" />
        <van-field v-model="form.stock" label="库存" type="digit" placeholder="请输入库存" :rules="rules.required" />
        <van-field v-model="form.unit" label="规格" placeholder="例如：5kg/箱" />
        <van-field v-model="form.description" label="商品说明" type="textarea" rows="3" placeholder="采收时间、种植方式、配送说明" />
        <van-field label="商品图片">
          <template #input>
            <div class="edit-image-field">
              <img v-if="form.image" :src="displayImageUrl(form.image)" alt="商品图片" referrerpolicy="no-referrer" />
              <van-uploader
              v-model="files"
              :max-count="1"
              accept="image/*"
              :max-size="5 * 1024 * 1024"
              :before-read="beforeRead"
              :after-read="afterRead"
              @oversize="onOversize"
            />
            </div>
          </template>
        </van-field>
      </van-cell-group>
      <p class="review-tip">保存修改后，商品会重新进入后台审核。</p>
      <van-button block round type="primary" native-type="submit" :loading="loading || uploadingImage">
        {{ uploadingImage ? '图片上传中' : '保存并重新提交审核' }}
      </van-button>
    </van-form>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import MobileHeader from '@/components/MobileHeader.vue'
import { displayImageUrl, listFarmerProducts, updateFarmerProduct, uploadProductImage } from '@/api/mobile'
import { useSessionStore } from '@/stores/session'

const route = useRoute()
const router = useRouter()
const session = useSessionStore()
const loading = ref(false)
const uploadingImage = ref(false)
const files = ref([])
const originalImage = ref('')
const form = reactive({
  productName: '',
  category: '',
  origin: '',
  price: '',
  stock: '',
  unit: '',
  description: '',
  image: ''
})

const rules = {
  required: [{ required: true, message: '请填写完整' }]
}

onMounted(async () => {
  const rows = await listFarmerProducts(session.profile)
  const product = rows.find((item) => String(item.id) === String(route.params.id))
  if (!product) {
    showToast('未找到要修改的商品')
    router.replace('/farmer')
    return
  }
  Object.assign(form, {
    productName: product.productName || '',
    category: product.category || '',
    origin: product.origin || session.profile.city || '',
    price: product.price || '',
    stock: product.stock || '',
    unit: product.unit || '',
    description: product.description || '',
    image: product.image || ''
  })
  originalImage.value = product.image || ''
  files.value = product.image ? [{ url: displayImageUrl(product.image), isImage: true }] : []
})

function beforeRead(file) {
  const rawFile = Array.isArray(file) ? file[0] : file
  if (!rawFile?.type?.startsWith('image/')) {
    showToast('请选择图片文件')
    return false
  }
  return true
}

function onOversize() {
  showToast('图片大小不能超过 5MB')
}

async function afterRead(file) {
  uploadingImage.value = true
  try {
    const result = await uploadProductImage(file.file)
    if (result.remote) {
      form.image = result.url
      files.value = [{ url: result.displayUrl || displayImageUrl(result.url), isImage: true }]
      showToast(result.metadataSaved === false ? '图片已上传，文件记录保存失败' : '图片上传成功')
      return
    }
    form.image = originalImage.value
    files.value = originalImage.value ? [{ url: displayImageUrl(originalImage.value), isImage: true }] : []
    showToast(result.message || '图片上传失败，请重试')
  } finally {
    uploadingImage.value = false
  }
}

async function submit() {
  loading.value = true
  try {
    const saved = await updateFarmerProduct(session.profile, route.params.id, { ...form })
    if (saved?.backendSaved === false) {
      showToast(saved?.errorMessage || "后端未更新，请检查网关和商品服务")
      return
    }
    showToast('已提交重新审核')
    router.replace('/farmer')
  } finally {
    loading.value = false
  }
}
</script>
