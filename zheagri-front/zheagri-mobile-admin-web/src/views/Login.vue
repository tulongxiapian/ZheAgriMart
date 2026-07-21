<template>
  <main class="login-mobile">
    <section class="login-hero">
      <div class="brand-seal">浙</div>
      <span>浙江特色农产品销售平台</span>
      <h1>移动用户端</h1>
      <p>消费者选购农产品，农户发布售卖农产品。</p>
    </section>

    <section class="login-panel">
      <van-form @submit="handleLogin">
        <van-cell-group inset>
          <van-field v-model="form.username" name="username" label="账号" placeholder="请输入账号" left-icon="contact-o" />
          <van-field v-model="form.password" name="password" label="密码" placeholder="请输入密码" type="password" left-icon="lock" />
        </van-cell-group>
        <van-button block round type="primary" native-type="submit" :loading="loading">登录</van-button>
      </van-form>
      <div class="login-actions">
        <button type="button" @click="fillDemo('consumer')">消费者账号</button>
        <button type="button" @click="fillDemo('farmer')">农户账号</button>
        <button type="button" @click="router.push('/register')">注册</button>
      </div>
    </section>
  </main>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { loginAccount } from '@/api/mobile'
import { useSessionStore } from '@/stores/session'

const router = useRouter()
const route = useRoute()
const session = useSessionStore()
const loading = ref(false)
const form = reactive({
  username: 'consumer',
  password: '123456'
})

function fillDemo(type) {
  form.username = type === 'farmer' ? 'farmer' : 'consumer'
  form.password = '123456'
}

async function handleLogin() {
  loading.value = true
  try {
    const result = await loginAccount({ ...form })
    session.signIn({
      token: result.token,
      profile: result.profile
    })
    showToast(session.isFarmer ? '已进入农户端' : '已进入消费者端')
    router.replace(route.query.redirect || '/home')
  } finally {
    loading.value = false
  }
}
</script>
