<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="isAdmin ? 6 : 8"><el-card><div class="stat"><div class="num">{{ stats.items }}</div><div class="label">启事总数</div></div></el-card></el-col>
      <el-col :span="isAdmin ? 6 : 8"><el-card><div class="stat"><div class="num">{{ stats.claims }}</div><div class="label">{{ isAdmin ? '认领申请' : '我的认领' }}</div></div></el-card></el-col>
      <el-col v-if="isAdmin" :span="6"><el-card><div class="stat"><div class="num">{{ stats.users }}</div><div class="label">注册用户</div></div></el-card></el-col>
      <el-col :span="isAdmin ? 6 : 8"><el-card><div class="stat"><div class="num">{{ stats.messages }}</div><div class="label">消息通知</div></div></el-card></el-col>
    </el-row>
    <el-card style="margin-top:20px">
      <template #header>系统简介</template>
      <p>欢迎使用校园失物招领与认领审核管理系统。失主可发布失物启事、搜索招领信息并提交认领申请；管理员负责审核认领申请、管理启事与分类，并通过数据统计掌握运营情况。</p>
      <p style="margin-top:12px;color:#666">核心流程：发布招领启事 → 失主提交认领 → 管理员审核 → 消息通知 → 线下归还 → 启事归档。</p>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getItemList, getClaimList, getMyClaims, getUserList, getMessages } from '../api'
import { useUserStore } from '../store'
const userStore = useUserStore()
const isAdmin = computed(() => userStore.isAdmin)
const stats = ref({ items: 0, claims: 0, users: 0, messages: 0 })
onMounted(async () => {
  try {
    const [items, claims, users, msgs] = await Promise.all([
      getItemList({ pageNum: 1, pageSize: 1 }),
      isAdmin.value ? getClaimList({ pageNum: 1, pageSize: 1 }) : getMyClaims({ pageNum: 1, pageSize: 1 }),
      isAdmin.value ? getUserList({ pageNum: 1, pageSize: 1 }) : Promise.resolve(null),
      getMessages()
    ])
    stats.value = {
      items: items?.total || 0,
      claims: claims?.total || 0,
      users: users?.total || 0,
      messages: msgs?.length || 0
    }
  } catch (e) { /* 忽略，展示 0 */ }
})
</script>

<style scoped>
.stat { text-align: center; padding: 10px 0; }
.num { font-size: 28px; font-weight: bold; color: #409eff; }
.label { color: #999; margin-top: 6px; }
</style>
