<template>
  <view class="login">
    <view class="logo">校园失物招领</view>
    <view class="sub">认领审核管理系统</view>
    <view class="form">
      <input v-model="form.username" class="input" placeholder="请输入账号" />
      <input v-model="form.password" class="input" password placeholder="请输入密码" />
      <button class="btn" :loading="loading" @click="handleLogin">登录</button>
      <view class="tip">测试账号：student / 密码：123456</view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { post } from '../../utils/request'
import { setLogin } from '../../store'

const loading = ref(false)
const form = reactive({ username: '', password: '' })
const handleLogin = async () => {
  if (!form.username || !form.password) {
    uni.showToast({ icon: 'none', title: '请输入账号和密码' })
    return
  }
  loading.value = true
  try {
    const data = await post('/auth/login', form)
    setLogin(data.token, { id: data.id, username: data.username, realName: data.realName, role: data.role })
    uni.showToast({ title: '登录成功' })
    setTimeout(() => uni.switchTab({ url: '/pages/index/index' }), 600)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login { min-height: 100vh; background: linear-gradient(135deg, #1e3c72, #2a5298); padding-top: 180rpx; }
.logo { text-align: center; color: #fff; font-size: 52rpx; font-weight: bold; }
.sub { text-align: center; color: #c8d8f0; font-size: 28rpx; margin-top: 16rpx; }
.form { margin: 80rpx 48rpx 0; background: #fff; border-radius: 20rpx; padding: 48rpx 32rpx; }
.input { height: 88rpx; background: #f7f8fa; border-radius: 12rpx; padding: 0 24rpx; margin-bottom: 28rpx; font-size: 30rpx; }
.btn { background: #2F5496; color: #fff; border-radius: 12rpx; font-size: 32rpx; }
.tip { text-align: center; color: #999; font-size: 24rpx; margin-top: 28rpx; }
</style>
