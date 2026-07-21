<template>
  <header class="site-header">
    <RouterLink class="brand" to="/">
      <span class="brand-mark">浙</span>
      <span>
        <strong>浙里优农</strong>
        <small>ZheAgriMart</small>
      </span>
    </RouterLink>

    <nav class="nav-links">
      <RouterLink to="/">
        <el-icon><House /></el-icon>
        首页
      </RouterLink>
      <RouterLink to="/products">
        <el-icon><Goods /></el-icon>
        农品商城
      </RouterLink>
      <RouterLink to="/trace">
        <el-icon><MapLocation /></el-icon>
        质量溯源
      </RouterLink>
      <RouterLink to="/sellers">
        <el-icon><UserFilled /></el-icon>
        合作农户
      </RouterLink>
      <RouterLink to="/farmer/center">
        <el-icon><Plus /></el-icon>
        农户入驻
      </RouterLink>
    </nav>

    <div class="header-actions">
      <el-input
        v-model="keyword"
        class="header-search"
        placeholder="搜索杨梅、白茶、胡柚"
        clearable
        @keyup.enter="goSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>

      <el-button v-if="!user.isLoggedIn" class="user-entry-button" @click="user.openLogin('登录后可购买农产品')">
        <el-icon><User /></el-icon>
        登录
      </el-button>
      <el-dropdown v-else trigger="click">
        <button class="user-chip" type="button">
          <el-icon><User /></el-icon>
          <span class="user-chip-name">{{ user.displayName }}</span>
        </button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item disabled>{{ user.profile?.phone || user.displayName }}</el-dropdown-item>
            <el-dropdown-item divided @click="user.logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>

      <RouterLink class="cart-button" to="/cart" aria-label="购物车">
        <el-badge :value="cart.count" :hidden="cart.count === 0">
          <el-button circle>
            <el-icon><ShoppingCart /></el-icon>
          </el-button>
        </el-badge>
      </RouterLink>
    </div>
  </header>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const cart = useCartStore()
const user = useUserStore()
const keyword = ref('')

function goSearch() {
  router.push({ path: '/products', query: { keyword: keyword.value } })
}
</script>
