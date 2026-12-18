<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo">失物招领管理系统</div>
      <el-menu :default-active="route.path" router background-color="#001529" text-color="#fff" active-text-color="#409eff">
        <el-menu-item index="/dashboard"><el-icon><House /></el-icon>首页</el-menu-item>
        <el-menu-item index="/items"><el-icon><List /></el-icon>失物招领</el-menu-item>
        <el-menu-item index="/publish"><el-icon><Plus /></el-icon>发布启事</el-menu-item>
        <el-menu-item index="/my-claims"><el-icon><Tickets /></el-icon>我的认领</el-menu-item>
        <el-menu-item index="/messages"><el-icon><Bell /></el-icon>消息中心</el-menu-item>
        <el-menu-item v-if="userStore.isAdmin" index="/admin/claims"><el-icon><EditPen /></el-icon>认领审核</el-menu-item>
        <el-menu-item v-if="userStore.isAdmin" index="/admin/categories"><el-icon><Folder /></el-icon>分类管理</el-menu-item>
        <el-menu-item v-if="userStore.isAdmin" index="/admin/users"><el-icon><User /></el-icon>用户管理</el-menu-item>
        <el-menu-item v-if="userStore.isAdmin" index="/admin/stats"><el-icon><DataAnalysis /></el-icon>数据统计</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span>{{ route.meta.title || '首页' }}</span>
        <div>
          <span style="margin-right:16px">{{ userStore.userInfo?.realName || '用户' }}</span>
          <el-button type="text" @click="handleLogout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store'
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout { height: 100%; }
.aside { background: #001529; }
.logo { height: 60px; line-height: 60px; color: #fff; text-align: center; font-size: 16px; font-weight: bold; }
.header { display: flex; align-items: center; justify-content: space-between; background: #fff; box-shadow: 0 1px 4px #ddd; }
.main { padding: 20px; }
</style>
