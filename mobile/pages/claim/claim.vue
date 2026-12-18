<template>
  <view class="page">
    <scroll-view scroll-y class="list" refresher-enabled :refresher-triggered="refreshing" @refresherrefresh="onRefresh" @scrolltolower="loadMore">
      <view class="list-inner">
        <view v-for="c in list" :key="c.id" class="card">
          <view class="head">
            <text class="title">认领申请 #{{ c.id }}</text>
            <text :class="['status', c.status]">{{ statusText(c.status) }}</text>
          </view>
          <view class="row">启事编号：{{ c.itemId }}</view>
          <view class="row">凭证：{{ c.featureDesc }}</view>
          <view class="row">提交时间：{{ fmt(c.createTime) }}</view>
        </view>
        <view v-if="list.length === 0 && !loading" class="empty">暂无认领记录</view>
        <view v-if="!hasMore && list.length > 0" class="more">没有更多了</view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { get } from '../../utils/request'
import state from '../../store'

const list = ref([])
const pageNum = ref(1)
const pageSize = 10
const hasMore = ref(true)
const loading = ref(false)
const refreshing = ref(false)
const statusText = s => ({ pending: '待审核', approved: '已通过', rejected: '已驳回' }[s] || s)
const fmt = t => (t ? String(t).replace('T', ' ').slice(0, 16) : '')
let reqSeq = 0

const loadData = async reset => {
  if (!state.token || loading.value) return
  if (reset) { pageNum.value = 1; list.value = []; hasMore.value = true }
  if (!hasMore.value) return
  const seq = ++reqSeq
  refreshing.value = loading.value = true
  try {
    const data = await get('/claim/my', { pageNum: pageNum.value, pageSize })
    if (seq !== reqSeq) return
    const records = data?.records || []
    list.value = reset ? records : list.value.concat(records)
    hasMore.value = records.length >= pageSize
    if (records.length > 0) pageNum.value++
  } catch (e) {
    // 请求封装已统一提示
  } finally {
    if (seq === reqSeq) {
      refreshing.value = false
      loading.value = false
    }
  }
}
const loadMore = () => { if (hasMore.value && !loading.value) loadData(false) }
const onRefresh = () => loadData(true)
onShow(() => loadData(true))
</script>

<style scoped>
.page { height: 100vh; }
.list { height: 100%; }
.list-inner { padding: 20rpx; }
.card { background: #fff; border-radius: 16rpx; padding: 24rpx; margin-bottom: 20rpx; }
.head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx; }
.title { font-size: 30rpx; font-weight: bold; }
.status { font-size: 24rpx; padding: 4rpx 14rpx; border-radius: 8rpx; }
.status.pending { background: #fff3e0; color: #ef6c00; }
.status.approved { background: #e8f5e9; color: #2e7d32; }
.status.rejected { background: #ffebee; color: #c62828; }
.row { font-size: 26rpx; color: #666; padding: 8rpx 0; }
.empty, .more { text-align: center; color: #999; font-size: 26rpx; padding: 40rpx 0; }
</style>
