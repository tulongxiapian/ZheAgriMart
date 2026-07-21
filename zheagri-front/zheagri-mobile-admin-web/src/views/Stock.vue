<template>
  <section class="screen">
    <MobileHeader title="移动平台" />
    <section class="empty-state-card">
      <van-icon name="wap-home-o" />
      <h2>入口已调整</h2>
      <p>移动端已改为消费者和农户使用。</p>
      <van-button round type="primary" @click="$router.replace('/home')">返回首页</van-button>
    </section>
  </section>
</template>

<script setup>
import MobileHeader from '@/components/MobileHeader.vue'
</script>
