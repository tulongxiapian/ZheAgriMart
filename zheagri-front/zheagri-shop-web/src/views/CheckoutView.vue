<template>
  <section class="page-hero compact-hero">
    <div>
      <span class="eyebrow">Checkout</span>
      <h1>确认订单</h1>
      <p>填写收货信息，平台将生成订单并交给对应卖家履约。</p>
    </div>
  </section>

  <section class="checkout-layout">
    <el-form class="address-form" label-position="top" :model="form">
      <h2>收货信息</h2>
      <el-form-item label="收货人">
        <el-input v-model="form.buyer" placeholder="请输入姓名或企业名称" />
      </el-form-item>
      <el-form-item label="联系电话">
        <el-input v-model="form.phone" placeholder="请输入手机号" />
      </el-form-item>
      <el-form-item label="收货地址">
        <el-input v-model="form.address" placeholder="请输入详细地址" />
      </el-form-item>
      <el-form-item label="配送备注">
        <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="例如送达时间、发票要求" />
      </el-form-item>
    </el-form>

    <aside class="order-panel">
      <h2>商品清单</h2>
      <div v-for="item in cart.checkedItems" :key="item.id" class="order-line">
        <img :src="item.image" :alt="item.productName" referrerpolicy="no-referrer" />
        <div>
          <strong>{{ item.productName }}</strong>
          <span>{{ item.quantity }} × ￥{{ item.price }}</span>
        </div>
      </div>
      <div class="order-total">
        <span>应付金额</span>
        <strong>￥{{ cart.checkedTotal.toFixed(2) }}</strong>
      </div>
      <el-button type="primary" size="large" :loading="submitting" :disabled="cart.checkedItems.length === 0" @click="submit">
        提交订单
      </el-button>
    </aside>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'
import { submitOrder } from '@/api/shop'

const router = useRouter()
const cart = useCartStore()
const user = useUserStore()
const submitting = ref(false)
const form = reactive({
  buyer: '',
  phone: '',
  address: '',
  remark: ''
})

function fillBuyerFromUser() {
  if (!user.profile) {
    return
  }
  form.buyer = form.buyer || user.displayName
  form.phone = form.phone || user.profile.phone || ''
}

onMounted(() => {
  fillBuyerFromUser()
  if (!user.isLoggedIn) {
    user.openLogin('请先登录后再提交订单')
  }
})

watch(() => user.profile, () => {
  fillBuyerFromUser()
})

async function submit() {
  if (!user.requireLogin('请先登录后再提交订单', () => submit())) {
    return
  }
  if (!form.buyer || !form.phone || !form.address) {
    ElMessage.warning('请完整填写收货信息')
    return
  }

  submitting.value = true
  try {
    const payload = {
      buyerId: user.profile?.id,
      buyer: form.buyer,
      phone: form.phone,
      address: form.address,
      remark: form.remark,
      product: cart.checkedItems.map((item) => item.productName).join('、'),
      amount: Number(cart.checkedTotal.toFixed(2)),
      items: cart.checkedItems
    }
    const result = await submitOrder(payload)
    if (result?.code === 200 || result?.data) {
      cart.clearChecked()
      ElMessage.success('订单提交成功')
      router.push('/products')
    }
  } finally {
    submitting.value = false
  }
}
</script>
