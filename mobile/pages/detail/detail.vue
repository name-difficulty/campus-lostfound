<template>
  <view class="page">
    <image v-if="item.imageUrl" class="banner" :src="item.imageUrl" mode="aspectFill" />
    <view class="card">
      <view class="title">{{ item.title }}
        <text :class="['tag', item.type === 'found' ? 'found' : 'lost']">{{ item.type === 'found' ? '招领' : '失物' }}</text>
      </view>
      <view class="row"><text class="label">地点</text><text>{{ item.location || '-' }}</text></view>
      <view class="row"><text class="label">时间</text><text>{{ fmt(item.happenTime) }}</text></view>
      <view class="row"><text class="label">状态</text><text>{{ statusText(item.status) }}</text></view>
      <view class="row"><text class="label">描述</text><text>{{ item.description || '-' }}</text></view>
    </view>
    <view class="claim-box" v-if="item.type === 'found' && item.status === 'online'">
      <input v-model="featureDesc" class="input" placeholder="填写物品特征作为认领凭证" />
      <input v-model="contactInfo" class="input" placeholder="联系方式（手机/微信）" />
      <button class="btn" @click="submitClaim">提交认领申请</button>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { get, post } from '../../utils/request'

const item = ref({})
const featureDesc = ref('')
const contactInfo = ref('')
const statusText = s => ({ online: '展示中', pending: '待审核', offline: '已下架', claimed: '已认领' }[s] || s)
const fmt = t => (t ? String(t).replace('T', ' ').slice(0, 16) : '-')

const load = async id => { item.value = await get('/item/' + id) }
const submitClaim = async () => {
  if (!featureDesc.value) { uni.showToast({ icon: 'none', title: '请填写物品特征' }); return }
  try {
    await post('/claim', { itemId: item.value.id, featureDesc: featureDesc.value, contactInfo: contactInfo.value })
    uni.showToast({ title: '提交成功' })
    setTimeout(() => uni.switchTab({ url: '/pages/claim/claim' }), 600)
  } catch (e) { /* 请求封装已提示 */ }
}
onLoad(options => load(options.id))
</script>

<style scoped>
.banner { width: 100%; height: 400rpx; }
.card { background: #fff; margin: 20rpx; border-radius: 16rpx; padding: 28rpx; }
.title { font-size: 36rpx; font-weight: bold; margin-bottom: 24rpx; }
.tag { font-size: 22rpx; padding: 4rpx 14rpx; border-radius: 8rpx; margin-left: 12rpx; }
.tag.found { background: #e8f5e9; color: #2e7d32; }
.tag.lost { background: #fff3e0; color: #ef6c00; }
.row { display: flex; padding: 14rpx 0; font-size: 28rpx; border-bottom: 1rpx solid #f0f0f0; }
.label { color: #999; width: 120rpx; flex-shrink: 0; }
.claim-box { background: #fff; margin: 20rpx; border-radius: 16rpx; padding: 28rpx; }
.input { height: 80rpx; background: #f7f8fa; border-radius: 12rpx; padding: 0 24rpx; margin-bottom: 20rpx; font-size: 28rpx; }
.btn { background: #2F5496; color: #fff; border-radius: 12rpx; font-size: 30rpx; }
</style>
