<template>
  <main class="screen">
    <MobileHeader title="注册账号" back />

    <van-tabs v-model:active="active" class="register-tabs">
      <van-tab title="消费者">
        <van-form class="form-card" @submit="submitConsumer">
          <van-cell-group inset>
            <van-field v-model="consumer.username" label="账号" placeholder="请输入账号" :rules="rules.username" />
            <van-field v-model="consumer.password" label="密码" type="password" placeholder="至少 6 位" :rules="rules.password" />
            <van-field v-model="consumer.name" label="姓名" placeholder="请输入姓名" :rules="rules.name" />
            <van-field v-model="consumer.phone" label="手机号" placeholder="请输入手机号" :rules="rules.phone" />
          </van-cell-group>
          <van-button block round type="primary" native-type="submit" :loading="loading">注册并登录</van-button>
        </van-form>
      </van-tab>

      <van-tab title="农户">
        <van-form class="form-card" @submit="submitFarmer">
          <van-cell-group inset>
            <van-field v-model="farmer.username" label="账号" placeholder="请输入账号" :rules="rules.username" />
            <van-field v-model="farmer.password" label="密码" type="password" placeholder="至少 6 位" :rules="rules.password" />
            <van-field v-model="farmer.farmerName" label="农户姓名" placeholder="请输入农户姓名" :rules="rules.name" />
            <van-field v-model="farmer.phone" label="手机号" placeholder="请输入手机号" :rules="rules.phone" />
            <van-field v-model="farmer.farmName" label="农场名称" placeholder="例如：仙居东篱农场" :rules="rules.required" />
            <van-field v-model="farmer.city" label="所在地区" placeholder="例如：台州仙居" :rules="rules.required" />
            <van-field v-model="farmer.address" label="详细地址" placeholder="请输入详细地址" :rules="rules.required" />
            <van-field v-model="farmer.mainProducts" label="主营产品" placeholder="例如：杨梅、茶叶" :rules="rules.required" />
            <van-field v-model="farmer.idNo" label="身份证号" placeholder="用于后台审核" />
            <van-field v-model="farmer.remark" label="农户说明" type="textarea" rows="2" placeholder="种植规模、采收能力、供货周期" />
          </van-cell-group>
          <van-button block round type="primary" native-type="submit" :loading="loading">提交入驻审核</van-button>
        </van-form>
      </van-tab>
    </van-tabs>
  </main>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import MobileHeader from '@/components/MobileHeader.vue'
import { registerConsumer, registerFarmer } from '@/api/mobile'
import { useSessionStore } from '@/stores/session'

const router = useRouter()
const session = useSessionStore()
const active = ref(0)
const loading = ref(false)

const consumer = reactive({
  username: '',
  password: '',
  name: '',
  phone: ''
})

const farmer = reactive({
  username: '',
  password: '',
  farmerName: '',
  phone: '',
  farmName: '',
  city: '',
  address: '',
  mainProducts: '',
  idNo: '',
  remark: ''
})

const rules = {
  username: [{ required: true, message: '请输入账号' }],
  password: [{ required: true, message: '请输入密码' }, { validator: (value) => String(value || '').length >= 6, message: '密码至少 6 位' }],
  name: [{ required: true, message: '请输入姓名' }],
  phone: [{ required: true, message: '请输入手机号' }],
  required: [{ required: true, message: '请填写完整' }]
}

async function submitConsumer() {
  loading.value = true
  try {
    const result = await registerConsumer({ ...consumer })
    session.signIn({ token: result.token, profile: result.profile })
    showToast('注册成功')
    router.replace('/home')
  } finally {
    loading.value = false
  }
}

async function submitFarmer() {
  loading.value = true
  try {
    const result = await registerFarmer({ ...farmer })
    session.signIn({ token: result.token, profile: result.profile })
    showToast('已提交后台审核')
    router.replace('/farmer')
  } finally {
    loading.value = false
  }
}
</script>
