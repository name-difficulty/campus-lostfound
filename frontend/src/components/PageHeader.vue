<template>
  <div class="page-header">
    <h2>{{ title }}</h2>
    <span v-if="subtitle">{{ subtitle }}</span>
    <slot />
  </div>
</template>

<script setup>
defineProps({ title: String, subtitle: String })
</script>

<style scoped>
.page-header { margin-bottom: 16px; }
.page-header h2 { display: inline-block; margin-right: 12px; }
.page-header span { color: #999; }
</style>
