<template>
  <text :class="['tag', status]">{{ text }}</text>
</template>

<script setup>
import { computed } from 'vue'
const props = defineProps({ status: String })
const text = computed(() => ({
  pending: '待审核', querying: '追问中', approved: '已通过', rejected: '已驳回',
  online: '展示中', offline: '已下架', claimed: '已认领'
}[props.status] || props.status))
</script>

<style scoped>
.tag { font-size: 22rpx; padding: 4rpx 14rpx; border-radius: 8rpx; }
.tag.pending { background: #fff3e0; color: #ef6c00; }
.tag.querying { background: #e3f2fd; color: #1565c0; }
.tag.approved, .tag.online { background: #e8f5e9; color: #2e7d32; }
.tag.rejected, .tag.offline { background: #ffebee; color: #c62828; }
.tag.claimed { background: #e3f2fd; color: #1565c0; }
</style>
