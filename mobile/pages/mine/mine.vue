<template>
  <view class="page">
    <view class="header">
      <view class="avatar">{{ (userInfo.realName || 'U').charAt(0) }}</view>
      <view class="name">{{ userInfo.realName || '未登录' }}</view>
      <view class="role">{{ userInfo.role === 'admin' ? '管理员' : '普通用户' }}</view>
    </view>
    <view class="menu">
      <view class="menu-item" @click="nav('/pages/claim/claim')"><text>我的认领</text><text class="arrow">›</text></view>
      <view class="menu-item" @click="nav('/pages/message/message')"><text>消息中心</text><text class="arrow">›</text></view>
    </view>
    <button class="logout" v-if="state.token" @click="handleLogout">退出登录</button>
    <button class="logout" v-else @click="nav('/pages/login/login')">去登录</button>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import state, { logout } from '../../store'

const userInfo = computed(() => state.userInfo || {})
const TAB_PAGES = ['/pages/index/index', '/pages/claim/claim', '/pages/message/message', '/pages/mine/mine']
const nav = url => (TAB_PAGES.includes(url) ? uni.switchTab({ url }) : uni.navigateTo({ url }))
const handleLogout = () => {
  logout()
  uni.showToast({ title: '已退出' })
  setTimeout(() => uni.reLaunch({ url: '/pages/login/login' }), 600)
}
</script>

<style scoped>
.header { background: linear-gradient(135deg, #1e3c72, #2a5298); padding: 60rpx 0 48rpx; text-align: center; color: #fff; }
.avatar { width: 120rpx; height: 120rpx; border-radius: 50%; background: rgba(255,255,255,.25); margin: 0 auto 20rpx; display: flex; align-items: center; justify-content: center; font-size: 52rpx; }
.name { font-size: 34rpx; font-weight: bold; }
.role { font-size: 24rpx; color: #c8d8f0; margin-top: 10rpx; }
.menu { background: #fff; margin: 20rpx; border-radius: 16rpx; }
.menu-item { display: flex; justify-content: space-between; padding: 32rpx; font-size: 30rpx; border-bottom: 1rpx solid #f0f0f0; }
.arrow { color: #ccc; }
.logout { margin: 40rpx 20rpx; background: #fff; color: #f56c6c; border-radius: 12rpx; font-size: 30rpx; }
</style>
