<template>
  <header class="mobile-header">
    <button v-if="back" class="icon-button" @click="$router.back()">
      <van-icon name="arrow-left" />
    </button>
    <div>
      <span>{{ eyebrow }}</span>
      <strong>{{ title }}</strong>
    </div>
    <button class="icon-button" @click="$router.push('/profile')">
      <van-icon name="manager-o" />
    </button>
  </header>
</template>

<script setup>
defineProps({
  title: { type: String, required: true },
  eyebrow: { type: String, default: '浙农优选' },
  back: { type: Boolean, default: false }
})
</script>
