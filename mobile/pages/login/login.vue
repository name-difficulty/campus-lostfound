<template>
  <view class="login">
    <view class="logo">校园失物招领</view>
    <view class="sub">认领审核管理系统</view>
    <view class="form">
      <template v-if="mode === 'login'">
        <input v-model="form.username" class="input" placeholder="请输入账号" />
        <input v-model="form.password" class="input" password placeholder="请输入密码" />
        <button class="btn" :loading="loading" @click="handleLogin">登录</button>
        <view class="tip">测试账号：student / 密码：123456</view>
        <view class="switch-line">还没有账号？<text class="link" @click="switchMode('register')">立即注册</text></view>
      </template>
      <template v-else>
        <input v-model="reg.username" class="input" placeholder="请输入账号（必填，20位以内）" maxlength="20" />
        <input v-model="reg.password" class="input" password placeholder="请输入密码（6-20位）" maxlength="20" />
        <input v-model="reg.confirmPassword" class="input" password placeholder="请再次输入密码" maxlength="20" />
        <input v-model="reg.realName" class="input" placeholder="姓名（选填）" maxlength="20" />
        <input v-model="reg.phone" class="input" type="number" placeholder="手机号（选填）" maxlength="11" />
        <button class="btn" :loading="loading" @click="handleRegister">注册</button>
        <view class="switch-line">已有账号？<text class="link" @click="switchMode('login')">返回登录</text></view>
      </template>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { post } from '../../utils/request'
import { setLogin } from '../../store'

const mode = ref('login')
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const reg = reactive({ username: '', password: '', confirmPassword: '', realName: '', phone: '' })
const switchMode = m => {
  if (loading.value) return
  mode.value = m
  if (m === 'register') {
    reg.username = ''
    reg.password = ''
    reg.confirmPassword = ''
    reg.realName = ''
    reg.phone = ''
  }
}
const handleLogin = async () => {
  if (loading.value) return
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
  } catch (e) {
    // 请求封装已统一提示
  } finally {
    loading.value = false
  }
}
const handleRegister = async () => {
  if (loading.value) return
  const username = reg.username.trim()
  if (!username || !reg.password) { uni.showToast({ icon: 'none', title: '请输入账号和密码' }); return }
  if (reg.password.length < 6 || reg.password.length > 20) { uni.showToast({ icon: 'none', title: '密码长度需为 6-20 位' }); return }
  if (reg.password !== reg.confirmPassword) { uni.showToast({ icon: 'none', title: '两次输入的密码不一致' }); return }
  if (reg.phone && !/^1\d{10}$/.test(reg.phone)) { uni.showToast({ icon: 'none', title: '请输入正确的手机号' }); return }
  loading.value = true
  try {
    await post('/auth/register', { username, password: reg.password, realName: reg.realName.trim(), phone: reg.phone })
    uni.showToast({ icon: 'success', title: '注册成功，请登录' })
    mode.value = 'login'
    form.username = username
    form.password = ''
  } catch (e) {
    // 请求封装已统一提示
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
.switch-line { text-align: center; color: #999; font-size: 26rpx; margin-top: 24rpx; }
.link { color: #2F5496; font-weight: bold; margin-left: 8rpx; }
</style>
