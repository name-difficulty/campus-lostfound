// 网络请求统一封装
// H5 调试：自动使用当前页面主机名（本机浏览器即 localhost），端口 8080；
// App 调试（真机 USB / 模拟器）：先在电脑执行一次 adb reverse tcp:8080 tcp:8080，
//   手机/模拟器的 127.0.0.1:8080 就会转发到电脑后端；
// 若手机与电脑在同一 Wi-Fi，也可把 APP-PLUS 改为电脑局域网 IP，如 http://192.168.1.10:8080
let BASE_URL = 'http://localhost:8080'
// #ifdef H5
BASE_URL = 'http://' + (typeof window !== 'undefined' && window.location ? window.location.hostname : 'localhost') + ':8080'
// #endif
// #ifdef APP-PLUS
BASE_URL = 'http://127.0.0.1:8080'
// #endif

function request(url, method = 'GET', data = {}) {
  const token = uni.getStorageSync('token')
  return new Promise((resolve, reject) => {
    uni.request({
      url: BASE_URL + url,
      method,
      data,
      header: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: 'Bearer ' + token } : {})
      },
      success: res => {
        const body = res.data
        if (res.statusCode === 401 || body.code === 401) {
          uni.removeStorageSync('token')
          uni.removeStorageSync('userInfo')
          uni.showToast({ icon: 'none', title: '登录已过期' })
          setTimeout(() => uni.reLaunch({ url: '/pages/login/login' }), 800)
          reject(body)
          return
        }
        if (body.code === 200) {
          resolve(body.data)
        } else {
          uni.showToast({ icon: 'none', title: body.message || '请求失败' })
          reject(body)
        }
      },
      fail: err => {
        uni.showToast({ icon: 'none', title: '网络异常' })
        reject(err)
      }
    })
  })
}

export const get = (url, data) => request(url, 'GET', data)
export const post = (url, data) => request(url, 'POST', data)
export const put = (url, data) => request(url, 'PUT', data)
export const del = url => request(url, 'DELETE')
export default request
