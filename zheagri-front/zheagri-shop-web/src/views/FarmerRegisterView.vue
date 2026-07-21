<template>
  <section class="page-hero compact-hero">
    <div>
      <span class="eyebrow">Farmer</span>
      <h1>农户入驻</h1>
      <p>注册成为平台农户，维护自己的农场信息，并发布可售卖的浙江特色农产品。</p>
    </div>
  </section>

  <section class="farmer-form-layout">
    <el-form ref="formRef" class="form-card" label-position="top" :model="form" :rules="rules">
      <h2>入驻信息</h2>
      <div class="form-grid two">
        <el-form-item label="农户姓名" prop="farmerName">
          <el-input v-model="form.farmerName" placeholder="例如：王师傅" />
        </el-form-item>
        <el-form-item label="农场/店铺名称" prop="farmName">
          <el-input v-model="form.farmName" placeholder="例如：仙居东岭杨梅园" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="用于平台联系和订单履约" />
        </el-form-item>
        <el-form-item label="所在城市" prop="city">
          <el-select v-model="form.city" placeholder="请选择城市">
            <el-option v-for="city in cities" :key="city" :label="city" :value="city" />
          </el-select>
        </el-form-item>
        <el-form-item label="所在区县" prop="district">
          <el-input v-model="form.district" placeholder="例如：仙居县" />
        </el-form-item>
        <el-form-item label="种植/养殖规模" prop="farmScale">
          <el-input v-model="form.farmScale" placeholder="例如：80亩 / 12个大棚" />
        </el-form-item>
      </div>
      <el-form-item label="详细地址" prop="address">
        <el-input v-model="form.address" placeholder="请输入基地或农场地址" />
      </el-form-item>
      <el-form-item label="主营农产品" prop="mainProducts">
        <el-input v-model="form.mainProducts" placeholder="例如：杨梅、茶叶、山核桃" />
      </el-form-item>
      <el-form-item label="农户介绍">
        <el-input v-model="form.intro" type="textarea" :rows="4" placeholder="介绍你的产地、种植方式和供货能力" />
      </el-form-item>
      <el-button type="primary" size="large" :loading="submitting" @click="submit">
        注册成为农户
      </el-button>
    </el-form>

    <aside class="farmer-benefits">
      <h2>农户可以做什么</h2>
      <article v-for="item in benefits" :key="item.title">
        <el-icon><component :is="item.icon" /></el-icon>
        <div>
          <h3>{{ item.title }}</h3>
          <p>{{ item.desc }}</p>
        </div>
      </article>
    </aside>
  </section>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useFarmerStore } from '@/stores/farmer'

const router = useRouter()
const farmer = useFarmerStore()
const formRef = ref()
const submitting = ref(false)
const cities = ['杭州', '宁波', '温州', '湖州', '嘉兴', '绍兴', '金华', '衢州', '舟山', '台州', '丽水']
const form = reactive({
  farmerName: '',
  farmName: '',
  phone: '',
  city: '杭州',
  district: '',
  address: '',
  farmScale: '',
  mainProducts: '',
  intro: ''
})

const rules = {
  farmerName: [{ required: true, message: '请输入农户姓名', trigger: 'blur' }],
  farmName: [{ required: true, message: '请输入农场或店铺名称', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  city: [{ required: true, message: '请选择城市', trigger: 'change' }],
  address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }],
  mainProducts: [{ required: true, message: '请输入主营农产品', trigger: 'blur' }]
}

const benefits = [
  { title: '注册农户身份', desc: '形成农户档案，后续可进入后台审核和权限分配。', icon: 'UserFilled' },
  { title: '发布售卖农产品', desc: '填写商品、价格、库存、图片后即可在商城前台展示。', icon: 'Goods' },
  { title: '连接订单履约', desc: '商品可进入购物车和订单流程，便于后续接入真实支付与配送。', icon: 'Tickets' }
]

async function submit() {
  await formRef.value.validate()
  submitting.value = true
  await farmer.register({ ...form })
  submitting.value = false
  router.push('/farmer/center')
}
</script>
