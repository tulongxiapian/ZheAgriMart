<template>
  <el-container class="admin-layout">
    <el-aside :width="collapsed ? '72px' : '236px'" class="admin-aside">
      <div class="brand" :class="{ collapsed }">
        <div class="brand-mark">浙</div>
        <div v-if="!collapsed" class="brand-text">
          <strong>浙里优农</strong>
          <span>后台管理系统</span>
        </div>
      </div>

      <el-scrollbar>
        <div v-for="group in menuGroups" :key="group.title" class="menu-group">
          <p v-if="!collapsed" class="menu-group-title">{{ group.title }}</p>
          <el-menu :default-active="route.path" router :collapse="collapsed" class="side-menu">
            <el-menu-item v-for="item in group.items" :key="item.path" :index="item.path">
              <el-icon><component :is="item.icon" /></el-icon>
              <template #title>{{ item.title }}</template>
            </el-menu-item>
          </el-menu>
        </div>
      </el-scrollbar>
    </el-aside>

    <el-container>
      <el-header class="admin-header">
        <div class="header-left">
          <el-button :icon="collapsed ? Expand : Fold" circle @click="collapsed = !collapsed" />
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>浙里优农</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-tag type="success" effect="light">{{ userStore.profile.dept }}</el-tag>
          <el-dropdown>
            <span class="user-entry">
              <el-avatar :size="32">浙</el-avatar>
              {{ userStore.profile.name }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowDown, Expand, Fold } from '@element-plus/icons-vue'
import { menuGroups } from '@/router/menu'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const collapsed = ref(false)

function logout() {
  userStore.signOut()
  router.replace('/login')
}
</script>
