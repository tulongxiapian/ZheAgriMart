<template>
  <article class="metric-card" :class="'metric-card--' + tone">
    <div class="metric-icon">
      <component :is="icon" />
    </div>
    <div class="metric-content">
      <span>{{ label }}</span>
      <strong>{{ value }}</strong>
      <em>{{ trend }}</em>
    </div>
  </article>
</template>

<script setup>
defineProps({
  label: { type: String, required: true },
  value: { type: [String, Number], required: true },
  trend: { type: String, default: '' },
  tone: { type: String, default: 'green' },
  icon: { type: String, default: 'DataLine' }
})
</script>
