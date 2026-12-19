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
      <view v-if="state.token" class="menu-item" @click="openPwd"><text>修改密码</text><text class="arrow">›</text></view>
    </view>
    <button class="logout" v-if="state.token" @click="handleLogout">退出登录</button>
    <button class="logout" v-else @click="nav('/pages/login/login')">去登录</button>

    <view v-if="pwdVisible" class="mask" @click="closePwd">
      <view class="dialog" @click.stop>
        <view class="dialog-title">修改密码</view>
        <input class="pwd-input" v-model="pwd.oldPassword" password placeholder="请输入原密码" />
        <input class="pwd-input" v-model="pwd.newPassword" password placeholder="请输入新密码（6-20位）" />
        <input class="pwd-input" v-model="pwd.confirmPassword" password placeholder="请再次输入新密码" />
        <view class="dialog-tip">修改成功后需要重新登录</view>
        <view class="dialog-actions">
          <button class="dialog-btn cancel" @click="closePwd">取消</button>
          <button class="dialog-btn confirm" :loading="saving" @click="submitPwd">确认修改</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { put } from '../../utils/request'
import state, { logout } from '../../store'

const userInfo = computed(() => state.userInfo || {})
const TAB_PAGES = ['/pages/index/index', '/pages/claim/claim', '/pages/message/message', '/pages/mine/mine']
const nav = url => (TAB_PAGES.includes(url) ? uni.switchTab({ url }) : uni.navigateTo({ url }))
const handleLogout = () => {
  logout()
  uni.showToast({ title: '已退出' })
  setTimeout(() => uni.reLaunch({ url: '/pages/login/login' }), 600)
}

const pwdVisible = ref(false)
const saving = ref(false)
const pwd = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const openPwd = () => {
  pwd.oldPassword = ''
  pwd.newPassword = ''
  pwd.confirmPassword = ''
  pwdVisible.value = true
}
const closePwd = () => { if (!saving.value) pwdVisible.value = false }
const submitPwd = async () => {
  if (saving.value) return
  if (!pwd.oldPassword) { uni.showToast({ icon: 'none', title: '请输入原密码' }); return }
  if (!pwd.newPassword) { uni.showToast({ icon: 'none', title: '请输入新密码' }); return }
  if (pwd.newPassword.length < 6 || pwd.newPassword.length > 20) { uni.showToast({ icon: 'none', title: '新密码长度需为 6-20 位' }); return }
  if (pwd.newPassword !== pwd.confirmPassword) { uni.showToast({ icon: 'none', title: '两次输入的新密码不一致' }); return }
  if (pwd.newPassword === pwd.oldPassword) { uni.showToast({ icon: 'none', title: '新密码不能与原密码相同' }); return }
  saving.value = true
  try {
    await put('/user/password', { oldPassword: pwd.oldPassword, newPassword: pwd.newPassword })
    saving.value = false
    pwdVisible.value = false
    logout()
    uni.showToast({ icon: 'none', title: '密码修改成功，请重新登录' })
    setTimeout(() => uni.reLaunch({ url: '/pages/login/login' }), 1200)
  } catch (e) {
    saving.value = false
  }
}
</script>

<style scoped>
.header { background: linear-gradient(135deg, #1e3c72, #2a5298); padding: 60rpx 0 48rpx; text-align: center; color: #fff; }
.avatar { width: 120rpx; height: 120rpx; border-radius: 50%; background: rgba(255,255,255,.25); margin: 0 auto 20rpx; display: flex; align-items: center; justify-content: center; font-size: 52rpx; }
.name { font-size: 34rpx; font-weight: bold; }
.role { font-size: 24rpx; color: #c8d8f0; margin-top: 10rpx; }
.menu { background: #fff; margin: 20rpx; border-radius: 16rpx; }
.menu-item { display: flex; justify-content: space-between; padding: 32rpx; font-size: 30rpx; border-bottom: 1rpx solid #f0f0f0; }
.menu-item:last-child { border-bottom: none; }
.arrow { color: #ccc; }
.logout { margin: 40rpx 20rpx; background: #fff; color: #f56c6c; border-radius: 12rpx; font-size: 30rpx; }
.mask { position: fixed; left: 0; top: 0; right: 0; bottom: 0; background: rgba(0,0,0,.45); display: flex; align-items: center; justify-content: center; z-index: 999; }
.dialog { width: 600rpx; background: #fff; border-radius: 20rpx; padding: 40rpx 32rpx 32rpx; box-sizing: border-box; }
.dialog-title { font-size: 32rpx; font-weight: bold; text-align: center; color: #303133; margin-bottom: 32rpx; }
.pwd-input { height: 84rpx; background: #f5f7fa; border-radius: 12rpx; padding: 0 24rpx; margin-bottom: 22rpx; font-size: 28rpx; }
.dialog-tip { font-size: 24rpx; color: #999; text-align: center; margin: 4rpx 0 24rpx; }
.dialog-actions { display: flex; gap: 20rpx; }
.dialog-btn { flex: 1; margin: 0; font-size: 28rpx; line-height: 2.4; border-radius: 12rpx; }
.dialog-btn.cancel { background: #f0f2f5; color: #666; }
.dialog-btn.confirm { background: #2F5496; color: #fff; }
</style>
