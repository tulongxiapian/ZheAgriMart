<template>
  <AppHeader />
  <main>
    <RouterView v-slot="{ Component, route }">
      <Transition name="page-soft" mode="out-in">
        <div :key="route.fullPath" class="route-page">
          <component :is="Component" />
        </div>
      </Transition>
    </RouterView>
  </main>
  <FooterBar />
  <UserLoginDialog />
</template>

<script setup>
import AppHeader from '@/components/AppHeader.vue'
import FooterBar from '@/components/FooterBar.vue'
import UserLoginDialog from '@/components/UserLoginDialog.vue'
</script>
