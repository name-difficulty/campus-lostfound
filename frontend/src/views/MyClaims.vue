<template>
  <el-card>
    <template #header>我的认领申请</template>
    <el-table :data="list" border style="width:100%">
      <el-table-column prop="id" label="编号" width="80" />
      <el-table-column prop="itemId" label="启事ID" width="90" />
      <el-table-column prop="featureDesc" label="认领凭证" />
      <el-table-column prop="status" label="状态" width="110">
        <template #default="{ row }"><el-tag :type="tagType(row.status)">{{ statusText(row.status) }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" width="170" />
    </el-table>
    <el-pagination background layout="prev, pager, next" :total="total" :page-size="query.pageSize" v-model:current-page="query.pageNum" @current-change="loadData" style="justify-content:center;margin-top:16px" />
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMyClaims } from '../api'
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10 })
const statusText = s => ({ pending: '待审核', approved: '已通过', rejected: '已驳回' }[s] || s)
const tagType = s => ({ pending: 'warning', approved: 'success', rejected: 'danger' }[s] || 'info')
const loadData = async () => {
  const data = await getMyClaims(query)
  list.value = data?.records || []
  total.value = data?.total || 0
}
onMounted(loadData)
</script>
