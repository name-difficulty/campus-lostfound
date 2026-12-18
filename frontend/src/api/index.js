import request from '../utils/request'

// 认证
export const login = data => request.post('/auth/login', data)
export const register = data => request.post('/auth/register', data)

// 用户
export const getUserInfo = () => request.get('/user/info')
export const getUserList = params => request.get('/admin/user/list', { params })
export const updateUserStatus = (id, status) => request.put(`/admin/user/${id}/status`, null, { params: { status } })

// 分类
export const getCategories = () => request.get('/category/list')
export const addCategory = data => request.post('/admin/category', data)
export const deleteCategory = id => request.delete(`/admin/category/${id}`)

// 启事
export const getItemList = params => request.get('/item/list', { params })
export const getItemDetail = id => request.get(`/item/${id}`)
export const publishItem = data => request.post('/item', data)
export const updateItem = (id, data) => request.put(`/item/${id}`, data)
export const deleteItem = id => request.delete(`/item/${id}`)
export const changeItemStatus = (id, status) => request.put(`/admin/item/${id}/status`, null, { params: { status } })

// 认领
export const submitClaim = data => request.post('/claim', data)
export const getMyClaims = params => request.get('/claim/my', { params })
export const getClaimList = params => request.get('/admin/claim/list', { params })
export const auditClaim = (id, data) => request.put(`/admin/claim/${id}/audit`, data)
export const followupClaim = (id, data) => request.put(`/admin/claim/${id}/followup`, data)
export const getClaimFollowups = id => request.get(`/claim/${id}/followups`)
export const replyFollowup = (id, data) => request.put(`/claim/followup/${id}/reply`, data)

// 消息
export const getMessages = () => request.get('/message/list')
export const markMessageRead = id => request.put(`/message/${id}/read`)
