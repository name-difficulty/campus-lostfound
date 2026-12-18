<template>
  <view class="page">
    <scroll-view scroll-y class="list" refresher-enabled :refresher-triggered="refreshing" @refresherrefresh="onRefresh">
      <view class="list-inner">
        <view v-for="m in list" :key="m.id" class="card" @click="read(m)">
          <view class="head">
            <text class="title">{{ m.title }}</text>
            <text v-if="m.isRead === 0" class="dot">未读</text>
          </view>
          <view class="content">{{ m.content }}</view>
          <view class="time">{{ fmt(m.createTime) }}</view>
        </view>
        <view v-if="list.length === 0" class="empty">暂无消息</view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { get, put } from '../../utils/request'
import state from '../../store'

const list = ref([])
const refreshing = ref(false)
const fmt = t => (t ? String(t).replace('T', ' ').slice(0, 16) : '')
let reqSeq = 0
const load = async () => {
  if (!state.token || refreshing.value) return
  const seq = ++reqSeq
  refreshing.value = true
  try {
    const data = await get('/message/list')
    if (seq === reqSeq) list.value = data || []
  } catch (e) {
    // 请求封装已统一提示
  } finally {
    if (seq === reqSeq) refreshing.value = false
  }
}
const read = async m => {
  if (m.isRead === 0) {
    try {
      await put('/message/' + m.id + '/read')
      m.isRead = 1
    } catch (e) {
      // 请求封装已统一提示
    }
  }
}
const onRefresh = load
onShow(load)
</script>

<style scoped>
.page { height: 100vh; }
.list { height: 100%; }
.list-inner { padding: 20rpx; }
.card { background: #fff; border-radius: 16rpx; padding: 24rpx; margin-bottom: 20rpx; }
.head { display: flex; justify-content: space-between; align-items: center; }
.title { font-size: 30rpx; font-weight: bold; }
.dot { font-size: 22rpx; color: #f56c6c; }
.content { font-size: 28rpx; color: #555; margin: 16rpx 0; }
.time { font-size: 22rpx; color: #bbb; }
.empty { text-align: center; color: #999; font-size: 26rpx; padding: 60rpx 0; }
</style>
