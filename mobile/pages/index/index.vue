<template>
  <view class="page">
    <view class="searchbar">
      <input v-model="keyword" class="search" placeholder="搜索失物/招领" @confirm="doSearch" />
      <button class="search-btn" size="mini" @click="doSearch">搜索</button>
    </view>
    <scroll-view scroll-y class="list" @scrolltolower="loadMore" refresher-enabled :refresher-triggered="refreshing" @refresherrefresh="onRefresh">
      <view v-for="item in list" :key="item.id" class="card" @click="goDetail(item.id)">
        <image v-if="item.imageUrl" class="thumb" :src="item.imageUrl" mode="aspectFill" />
        <view class="info">
          <view class="title">{{ item.title }}</view>
          <view class="meta">
            <text :class="['tag', item.type === 'found' ? 'found' : 'lost']">{{ item.type === 'found' ? '招领' : '失物' }}</text>
            <text class="loc">{{ item.location || '地点未知' }}</text>
          </view>
          <view class="time">{{ item.createTime }}</view>
        </view>
      </view>
      <view v-if="list.length === 0 && !loading" class="empty">暂无启事</view>
      <view v-if="loadingMore" class="more">加载中...</view>
      <view v-if="!hasMore && list.length > 0" class="more">没有更多了</view>
    </scroll-view>
    <view class="fab" @click="goPublish">+</view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { get } from '../../utils/request'

const list = ref([])
const keyword = ref('')
const pageNum = ref(1)
const pageSize = 10
const hasMore = ref(true)
const loading = ref(false)
const loadingMore = ref(false)
const refreshing = ref(false)

const loadData = async (reset = false) => {
  if (reset) { pageNum.value = 1; list.value = []; hasMore.value = true }
  if (!hasMore.value) return
  loading.value = loadingMore.value = !reset
  try {
    const data = await get('/item/list', { pageNum: pageNum.value, pageSize, title: keyword.value })
    const records = data?.records || []
    list.value = list.value.concat(records)
    hasMore.value = records.length >= pageSize
    if (records.length > 0) pageNum.value++
  } finally {
    loading.value = loadingMore.value = false
    refreshing.value = false
  }
}
const loadMore = () => { if (hasMore.value && !loadingMore.value) loadData(false) }
const onRefresh = () => { refreshing.value = true; loadData(true) }
const doSearch = () => loadData(true)
const goDetail = id => uni.navigateTo({ url: `/pages/detail/detail?id=${id}` })
const goPublish = () => uni.navigateTo({ url: '/pages/publish/publish' })

onPullDownRefresh(onRefresh)
onReachBottom(loadMore)
onLoad(() => loadData(true))
</script>

<style scoped>
.page { display: flex; flex-direction: column; height: 100vh; }
.searchbar { display: flex; padding: 20rpx; background: #fff; }
.search { flex: 1; height: 72rpx; background: #f5f5f5; border-radius: 36rpx; padding: 0 28rpx; font-size: 28rpx; }
.search-btn { margin-left: 16rpx; background: #2F5496; color: #fff; }
.list { flex: 1; padding: 20rpx; }
.card { display: flex; gap: 20rpx; background: #fff; border-radius: 16rpx; padding: 20rpx; margin-bottom: 20rpx; }
.thumb { width: 160rpx; height: 160rpx; border-radius: 12rpx; }
.info { flex: 1; }
.title { font-size: 32rpx; font-weight: bold; margin-bottom: 12rpx; }
.meta { display: flex; align-items: center; gap: 16rpx; }
.tag { font-size: 22rpx; padding: 4rpx 12rpx; border-radius: 8rpx; }
.tag.found { background: #e8f5e9; color: #2e7d32; }
.tag.lost { background: #fff3e0; color: #ef6c00; }
.loc { font-size: 24rpx; color: #888; }
.time { font-size: 22rpx; color: #bbb; margin-top: 12rpx; }
.empty, .more { text-align: center; color: #999; font-size: 26rpx; padding: 40rpx 0; }
.fab { position: fixed; right: 40rpx; bottom: 60rpx; width: 100rpx; height: 100rpx; border-radius: 50%; background: #2F5496; color: #fff; font-size: 60rpx; display: flex; align-items: center; justify-content: center; box-shadow: 0 8rpx 24rpx rgba(47,84,150,.4); }
</style>
