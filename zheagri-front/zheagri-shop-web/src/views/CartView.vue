<template>
  <section class="page-hero compact-hero">
    <div>
      <span class="eyebrow">Cart</span>
      <h1>购物车</h1>
      <p>集中管理已选农产品，调整数量后提交订单。</p>
    </div>
  </section>

  <section class="cart-layout">
    <div class="cart-list">
      <article v-for="item in cart.items" :key="item.id" class="cart-item">
        <el-checkbox v-model="item.checked" />
        <img :src="item.image" :alt="item.productName" referrerpolicy="no-referrer" />
        <div class="cart-item-main">
          <h3>{{ item.productName }}</h3>
          <p>{{ item.origin }} · {{ item.sellerName }}</p>
          <span>￥{{ item.price }} / {{ item.unit }}</span>
        </div>
        <el-input-number :model-value="item.quantity" :min="1" @change="(value) => cart.setQuantity(item.id, value)" />
        <strong>￥{{ (item.price * item.quantity).toFixed(2) }}</strong>
        <el-button circle @click="cart.remove(item.id)" aria-label="删除">
          <el-icon><Delete /></el-icon>
        </el-button>
      </article>

      <el-empty v-if="cart.items.length === 0" description="购物车还是空的">
        <RouterLink to="/products">
          <el-button type="primary">去选购</el-button>
        </RouterLink>
      </el-empty>
    </div>

    <aside class="checkout-panel">
      <h2>订单汇总</h2>
      <div>
        <span>已选商品</span>
        <strong>{{ cart.checkedItems.length }} 件</strong>
      </div>
      <div>
        <span>商品金额</span>
        <strong>￥{{ cart.checkedTotal.toFixed(2) }}</strong>
      </div>
      <div>
        <span>配送服务</span>
        <strong>产地直发</strong>
      </div>
      <el-button type="primary" size="large" :disabled="cart.checkedItems.length === 0" @click="goCheckout">
        去结算
      </el-button>
    </aside>
  </section>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const cart = useCartStore()
const user = useUserStore()

function goCheckout() {
  if (cart.checkedItems.length === 0) {
    return
  }
  if (user.requireLogin('请先登录后再结算订单', () => router.push('/checkout'))) {
    router.push('/checkout')
  }
}
</script>
