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

          <view v-if="(followups[c.id] || []).length" class="fu-list">
            <view class="fu-title">审核追问</view>
            <view v-for="f in followups[c.id]" :key="f.id" class="fu-item">
              <view class="fu-line">追问：{{ f.question }}</view>
              <view v-if="f.reply" class="fu-line reply">我的回复：{{ f.reply }}</view>
              <view v-else class="fu-line waiting">待回复</view>
            </view>
          </view>

          <view v-if="c.status === 'querying' && pendingOf(c.id)" class="reply-box">
            <textarea class="reply-input" v-model="replyText[c.id]" maxlength="500" auto-height placeholder="请输入对管理员追问的回复（500 字以内）" />
            <button class="reply-btn" :disabled="sendingId === c.id" @click="reply(c, pendingOf(c.id))">{{ sendingId === c.id ? '提交中...' : '提交回复' }}</button>
          </view>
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
import { get, put } from '../../utils/request'
import state from '../../store'

const list = ref([])
const pageNum = ref(1)
const pageSize = 10
const hasMore = ref(true)
const loading = ref(false)
const refreshing = ref(false)
const followups = ref({})
const replyText = ref({})
const sendingId = ref(0)
const statusText = s => ({ pending: '待审核', querying: '待回复追问', approved: '已通过', rejected: '已驳回' }[s] || s)
const fmt = t => (t ? String(t).replace('T', ' ').slice(0, 16) : '')
const pendingOf = id => (followups.value[id] || []).find(f => !f.reply)
let reqSeq = 0

const loadFollowups = async records => {
  await Promise.all(records.map(async c => {
    try {
      const data = await get(`/claim/${c.id}/followups`)
      followups.value = { ...followups.value, [c.id]: data || [] }
    } catch (e) {
      // 请求封装已统一提示
    }
  }))
}

const loadData = async reset => {
  if (!state.token || loading.value) return
  if (reset) { pageNum.value = 1; list.value = []; followups.value = {}; hasMore.value = true }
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
    loadFollowups(records)
  } catch (e) {
    // 请求封装已统一提示
  } finally {
    if (seq === reqSeq) {
      refreshing.value = false
      loading.value = false
    }
  }
}
const reply = async (c, f) => {
  const text = (replyText.value[c.id] || '').trim()
  if (!text) {
    uni.showToast({ icon: 'none', title: '请输入回复内容' })
    return
  }
  if (sendingId.value) return
  sendingId.value = c.id
  try {
    await put(`/claim/followup/${f.id}/reply`, { reply: text })
    uni.showToast({ icon: 'success', title: '回复成功' })
    replyText.value = { ...replyText.value, [c.id]: '' }
    await loadData(true)
  } catch (e) {
    // 请求封装已统一提示
  } finally {
    sendingId.value = 0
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
.status.querying { background: #e3f2fd; color: #1565c0; }
.status.approved { background: #e8f5e9; color: #2e7d32; }
.status.rejected { background: #ffebee; color: #c62828; }
.row { font-size: 26rpx; color: #666; padding: 8rpx 0; }
.fu-list { margin-top: 16rpx; padding-top: 16rpx; border-top: 1px dashed #e5e5e5; }
.fu-title { font-size: 26rpx; font-weight: bold; color: #333; margin-bottom: 10rpx; }
.fu-item { background: #f7f8fa; border-radius: 10rpx; padding: 14rpx 16rpx; margin-bottom: 10rpx; }
.fu-line { font-size: 25rpx; color: #444; line-height: 1.6; word-break: break-all; }
.fu-line.reply { color: #2e7d32; margin-top: 6rpx; }
.fu-line.waiting { color: #ef6c00; margin-top: 6rpx; }
.reply-box { margin-top: 16rpx; }
.reply-input { width: 100%; box-sizing: border-box; min-height: 120rpx; border: 1px solid #dcdfe6; border-radius: 10rpx; padding: 12rpx; font-size: 26rpx; background: #fafafa; }
.reply-btn { margin-top: 14rpx; background: #1989fa; color: #fff; font-size: 27rpx; border-radius: 10rpx; line-height: 2.4; }
.reply-btn[disabled] { opacity: 0.6; }
.empty, .more { text-align: center; color: #999; font-size: 26rpx; padding: 40rpx 0; }
</style>
