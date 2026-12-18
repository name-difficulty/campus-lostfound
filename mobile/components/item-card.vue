<template>
  <view class="card" @click="$emit('click', item)">
    <image v-if="item.imageUrl" class="thumb" :src="item.imageUrl" mode="aspectFill" />
    <view class="info">
      <view class="title">{{ item.title }}</view>
      <view class="desc">{{ item.description || '暂无描述' }}</view>
    </view>
  </view>
</template>

<script setup>
defineProps({ item: { type: Object, required: true } })
defineEmits(['click'])
</script>

<style scoped>
.card { display: flex; gap: 16rpx; background: #fff; border-radius: 12rpx; padding: 16rpx; }
.thumb { width: 120rpx; height: 120rpx; border-radius: 8rpx; }
.info { flex: 1; }
.title { font-size: 30rpx; font-weight: bold; }
.desc { font-size: 24rpx; color: #888; margin-top: 10rpx; }
</style>
