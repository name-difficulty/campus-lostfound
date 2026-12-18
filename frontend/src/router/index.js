import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../views/Layout.vue'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '首页' } },
      { path: 'items', name: 'ItemList', component: () => import('../views/ItemList.vue'), meta: { title: '失物招领' } },
      { path: 'item/:id', name: 'ItemDetail', component: () => import('../views/ItemDetail.vue'), meta: { title: '启事详情' } },
      { path: 'publish', name: 'ItemPublish', component: () => import('../views/ItemPublish.vue'), meta: { title: '发布启事' } },
      { path: 'my-claims', name: 'MyClaims', component: () => import('../views/MyClaims.vue'), meta: { title: '我的认领' } },
      { path: 'messages', name: 'Messages', component: () => import('../views/Messages.vue'), meta: { title: '消息中心' } },
      { path: 'admin/claims', name: 'ClaimAudit', component: () => import('../views/ClaimAudit.vue'), meta: { title: '认领审核', admin: true } },
      { path: 'admin/categories', name: 'Categories', component: () => import('../views/Categories.vue'), meta: { title: '分类管理', admin: true } },
      { path: 'admin/users', name: 'UserManage', component: () => import('../views/UserManage.vue'), meta: { title: '用户管理', admin: true } },
      { path: 'admin/stats', name: 'Statistics', component: () => import('../views/Statistics.vue'), meta: { title: '数据统计', admin: true } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：未登录重定向登录页
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next({ path: '/login' })
    return
  }
  if (to.meta.admin) {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')
    if (userInfo?.role !== 'admin') {
      next({ path: '/dashboard' })
      return
    }
  }
  next()
})

export default router
