<template>
  <el-card shadow="hover" class="item-card" @click="$emit('detail', item.id)">
    <div class="thumb">
      <el-icon v-if="!item.imageUrl" :size="40"><Picture /></el-icon>
      <img v-else :src="item.imageUrl" alt="物品图片" />
    </div>
    <div class="title">{{ item.title }}</div>
    <div class="meta">
      <el-tag :type="item.type === 'found' ? 'success' : 'warning'" size="small">{{ item.type === 'found' ? '招领' : '失物' }}</el-tag>
      <span>{{ item.location || '地点未知' }}</span>
    </div>
    <div class="time">{{ item.createTime }}</div>
  </el-card>
</template>

<script setup>
defineProps({ item: { type: Object, required: true } })
defineEmits(['detail'])
</script>

<style scoped>
.item-card { cursor: pointer; }
.thumb { height: 120px; background: #f0f2f5; display: flex; align-items: center; justify-content: center; color: #bbb; overflow: hidden; }
.thumb img { width: 100%; height: 100%; object-fit: cover; }
.title { font-weight: bold; margin: 10px 0 6px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.meta { display: flex; align-items: center; gap: 8px; font-size: 12px; color: #666; }
.time { font-size: 11px; color: #aaa; margin-top: 6px; }
</style>
