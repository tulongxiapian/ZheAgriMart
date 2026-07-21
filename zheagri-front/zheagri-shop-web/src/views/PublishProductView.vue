<template>
  <section class="page-hero compact-hero">
    <div>
      <span class="eyebrow">Publish</span>
      <h1>发布农产品</h1>
      <p>填写商品信息后，农产品会进入商城展示，并标记为农户发布。</p>
    </div>
  </section>

  <section class="publish-layout">
    <el-form ref="formRef" class="form-card" label-position="top" :model="form" :rules="rules">
      <h2>商品信息</h2>
      <div class="form-grid two">
        <el-form-item label="农产品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="例如：仙居东岭杨梅家庭装" />
        </el-form-item>
        <el-form-item label="商品分类" prop="category">
          <el-select v-model="form.category">
            <el-option v-for="item in categories.slice(1)" :key="item" :label="item" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="销售价格" prop="price">
          <el-input-number v-model="form.price" :min="1" :precision="0" />
        </el-form-item>
        <el-form-item label="库存数量" prop="stock">
          <el-input-number v-model="form.stock" :min="1" :precision="0" />
        </el-form-item>
        <el-form-item label="销售单位" prop="unit">
          <el-input v-model="form.unit" placeholder="例如：5kg/箱" />
        </el-form-item>
        <el-form-item label="产地" prop="origin">
          <el-input v-model="form.origin" placeholder="默认使用农户所在地" />
        </el-form-item>
      </div>
      <el-form-item label="农产品图片" prop="image">
        <el-upload
          class="product-image-upload"
          drag
          accept="image/*"
          :show-file-list="false"
          :before-upload="handleImageUpload"
        >
          <img v-if="form.image" class="uploaded-image" :src="form.image" alt="农产品图片预览" referrerpolicy="no-referrer" />
          <template v-else>
            <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
            <div class="el-upload__text">拖拽图片到这里，或点击选择本地图片</div>
          </template>
        </el-upload>
        <div class="upload-helper">
          <el-icon><Picture /></el-icon>
          <span>{{ imageUploadTip }}</span>
          <el-button v-if="form.image" link type="primary" @click="clearImage">重新选择</el-button>
        </div>
      </el-form-item>
      <el-form-item label="商品卖点">
        <el-input v-model="tagText" placeholder="用顿号分隔，例如：农户直供、当天采收、产地现发" />
      </el-form-item>
      <el-form-item label="商品介绍" prop="description">
        <el-input v-model="form.description" type="textarea" :rows="4" placeholder="介绍种植方式、口感、包装和配送方式" />
      </el-form-item>
      <el-button type="primary" size="large" :loading="submitting" @click="submit">
        确认发布
      </el-button>
    </el-form>

    <aside class="publish-preview">
      <h2>发布预览</h2>
      <img :src="previewImage" :alt="form.productName || '农产品预览'" referrerpolicy="no-referrer" />
      <h3>{{ form.productName || '农产品名称' }}</h3>
      <p>{{ form.origin || '浙江产地' }} · {{ form.category }}</p>
      <strong>￥{{ form.price || 0 }} / {{ form.unit }}</strong>
      <div class="tag-row">
        <span v-for="item in tags" :key="item">{{ item }}</span>
      </div>
    </aside>
  </section>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useFarmerStore } from '@/stores/farmer'
import { uploadProductImage } from '@/api/shop'
import { categories, imageAssets } from '@/data/products'

const router = useRouter()
const farmer = useFarmerStore()
const formRef = ref()
const submitting = ref(false)
const uploadingImage = ref(false)
const imageUploadTip = ref('支持 JPG、PNG、WebP 等图片，建议不超过 5MB。')
const tagText = ref('农户直供、产地现发、平台溯源')
const form = reactive({
  productName: '',
  category: '鲜果',
  price: 68,
  stock: 100,
  unit: '5kg/箱',
  origin: '',
  image: '',
  description: ''
})

const rules = {
  productName: [{ required: true, message: '请输入农产品名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'change' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'change' }],
  unit: [{ required: true, message: '请输入销售单位', trigger: 'blur' }],
  image: [{ required: true, message: '请上传农产品图片', trigger: 'change' }],
  description: [{ required: true, message: '请输入商品介绍', trigger: 'blur' }]
}

const tags = computed(() => tagText.value.split(/[、,，]/).map((item) => item.trim()).filter(Boolean))
const previewImage = computed(() => form.image || imageAssets.market)

async function handleImageUpload(file) {
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    return false
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 5MB')
    return false
  }

  uploadingImage.value = true
  imageUploadTip.value = '图片上传中...'
  try {
    const result = await uploadProductImage(file)
    form.image = result.url
    imageUploadTip.value = result.mode === 'remote'
      ? '图片已上传到文件服务。'
      : '文件服务未连接，已使用本地图片预览保存。'
    ElMessage.success('图片已选择')
    formRef.value?.validateField('image')
  } finally {
    uploadingImage.value = false
  }
  return false
}

function clearImage() {
  form.image = ''
  imageUploadTip.value = '支持 JPG、PNG、WebP 等图片，建议不超过 5MB。'
}

async function submit() {
  if (!farmer.isFarmer) {
    ElMessage.warning('请先注册农户')
    router.push('/farmer/register')
    return
  }
  await formRef.value.validate()
  submitting.value = true
  await farmer.publish({
    ...form,
    image: previewImage.value,
    tags: tags.value,
    specs: ['农户自主发布', '平台待审核', '产地直发']
  })
  submitting.value = false
  router.push('/farmer/center')
}
</script>
