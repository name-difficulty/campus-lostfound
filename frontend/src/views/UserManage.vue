<template>
  <el-card>
    <template #header>用户管理</template>
    <el-table :data="list" border>
      <el-table-column prop="id" label="编号" width="80" />
      <el-table-column prop="username" label="账号" />
      <el-table-column prop="realName" label="姓名" />
      <el-table-column prop="phone" label="电话" />
      <el-table-column prop="role" label="角色" width="100">
        <template #default="{ row }"><el-tag :type="row.role === 'admin' ? 'danger' : 'info'">{{ row.role === 'admin' ? '管理员' : '普通用户' }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" type="danger" size="small" @click="toggle(row, 0)">禁用</el-button>
          <el-button v-else type="success" size="small" @click="toggle(row, 1)">启用</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination background layout="prev, pager, next" :total="total" :page-size="query.pageSize" v-model:current-page="query.pageNum" @current-change="load" style="justify-content:center;margin-top:16px" />
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserList, updateUserStatus } from '../api'
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10 })
const load = async () => { const data = await getUserList(query); list.value = data?.records || []; total.value = data?.total || 0 }
const toggle = async (row, status) => { await updateUserStatus(row.id, status); ElMessage.success('操作成功'); load() }
onMounted(load)
</script>
