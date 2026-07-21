<template>
  <main class="mobile-shell">
    <router-view />
    <van-tabbar route safe-area-inset-bottom>
      <van-tabbar-item v-for="item in tabs" :key="item.to" :to="item.to" :icon="item.icon">
        {{ item.label }}
      </van-tabbar-item>
    </van-tabbar>
  </main>
</template>

<script setup>
import { computed } from 'vue'
import { useSessionStore } from '@/stores/session'

const session = useSessionStore()

const consumerTabs = [
  { to: '/home', icon: 'wap-home-o', label: '首页' },
  { to: '/market', icon: 'shop-o', label: '选购' },
  { to: '/orders', icon: 'orders-o', label: '订单' },
  { to: '/profile', icon: 'manager-o', label: '我的' }
]

const farmerTabs = [
  { to: '/home', icon: 'wap-home-o', label: '首页' },
  { to: '/farmer', icon: 'shop-collect-o', label: '农户' },
  { to: '/orders', icon: 'orders-o', label: '订单' },
  { to: '/profile', icon: 'manager-o', label: '我的' }
]

const tabs = computed(() => session.isFarmer ? farmerTabs : consumerTabs)
</script>
