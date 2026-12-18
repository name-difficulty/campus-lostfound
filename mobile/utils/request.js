// 网络请求统一封装
// H5 调试用 localhost；真机调试需改为电脑局域网 IP，如 http://192.168.1.10:8080
const BASE_URL = 'http://localhost:8080'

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
