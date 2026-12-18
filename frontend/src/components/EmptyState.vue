<template>
  <div class="empty">
    <el-icon :size="60"><Box /></el-icon>
    <p>{{ text }}</p>
  </div>
</template>

<script setup>
defineProps({ text: { type: String, default: '暂无数据' } })
</script>

<style scoped>
.empty { text-align: center; color: #bbb; padding: 40px 0; }
.empty p { margin-top: 12px; }
</style>
