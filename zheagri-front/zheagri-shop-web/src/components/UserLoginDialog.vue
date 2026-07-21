<template>
  <el-dialog
    v-model="user.loginDialogVisible"
    class="login-dialog"
    width="420px"
    append-to-body
    align-center
  >
    <template #header>
      <div class="login-dialog-title">
        <span>用户登录</span>
        <small>登录后可购买商品、提交订单</small>
      </div>
    </template>

    <p v-if="user.loginMessage" class="login-dialog-tip">{{ user.loginMessage }}</p>

    <el-tabs v-model="mode" stretch>
      <el-tab-pane label="账号登录" name="login">
        <el-form label-position="top" :model="loginForm">
          <el-form-item label="手机号 / 用户名">
            <el-input v-model.trim="loginForm.account" placeholder="请输入手机号或用户名" clearable />
          </el-form-item>
          <el-form-item label="密码">
            <el-input
              v-model="loginForm.password"
              placeholder="请输入密码"
              show-password
              type="password"
              @keyup.enter="submitLogin"
            />
          </el-form-item>
          <el-button type="primary" class="login-submit" :loading="user.loading" @click="submitLogin">
            登录
          </el-button>
        </el-form>
      </el-tab-pane>

      <el-tab-pane label="快速注册" name="register">
        <el-form label-position="top" :model="registerForm">
          <el-form-item label="昵称">
            <el-input v-model.trim="registerForm.nickname" placeholder="例如：杭州优选用户" clearable />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model.trim="registerForm.phone" placeholder="请输入手机号" clearable />
          </el-form-item>
          <el-form-item label="密码">
            <el-input
              v-model="registerForm.password"
              placeholder="至少 6 位"
              show-password
              type="password"
              @keyup.enter="submitRegister"
            />
          </el-form-item>
          <el-button type="primary" class="login-submit" :loading="user.loading" @click="submitRegister">
            注册并登录
          </el-button>
        </el-form>
      </el-tab-pane>
    </el-tabs>

    <div class="farmer-login-link">
      <span>需要发布农产品？</span>
      <el-button link type="primary" @click="goFarmerRegister">申请农户入驻</el-button>
    </div>
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const user = useUserStore()
const mode = ref('login')

const loginForm = reactive({
  account: '',
  password: ''
})

const registerForm = reactive({
  nickname: '',
  phone: '',
  password: ''
})

async function submitLogin() {
  if (!loginForm.account || !loginForm.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  await user.login({ ...loginForm })
}

async function submitRegister() {
  if (!registerForm.nickname || !registerForm.phone || !registerForm.password) {
    ElMessage.warning('请完整填写注册信息')
    return
  }
  if (registerForm.password.length < 6) {
    ElMessage.warning('密码至少 6 位')
    return
  }
  await user.register({ ...registerForm })
}

function goFarmerRegister() {
  user.loginDialogVisible = false
  router.push('/farmer/register')
}
</script>
