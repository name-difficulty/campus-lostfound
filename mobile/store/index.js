import { reactive } from 'vue'

const state = reactive({
  token: uni.getStorageSync('token') || '',
  userInfo: uni.getStorageSync('userInfo') || null
})

export function setLogin(token, userInfo) {
  state.token = token
  state.userInfo = userInfo
  uni.setStorageSync('token', token)
  uni.setStorageSync('userInfo', userInfo)
}

export function logout() {
  state.token = ''
  state.userInfo = null
  uni.removeStorageSync('token')
  uni.removeStorageSync('userInfo')
}

export default state
