<template>
  <article class="record-card">
    <div class="record-head">
      <div>
        <h3>{{ title }}</h3>
        <p>{{ subtitle }}</p>
      </div>
      <StatusPill v-if="status" :value="status" />
    </div>
    <div class="record-grid">
      <div v-for="item in fields" :key="item.label">
        <span>{{ item.label }}</span>
        <strong>{{ item.value }}</strong>
      </div>
    </div>
    <div v-if="$slots.actions" class="record-actions">
      <slot name="actions" />
    </div>
  </article>
</template>

<script setup>
import StatusPill from '@/components/StatusPill.vue'

defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
  status: { type: String, default: '' },
  fields: { type: Array, default: () => [] }
})
</script>
