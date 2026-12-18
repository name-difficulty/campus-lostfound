<template>
  <el-card>
    <template #header>认领审核（管理员）</template>
    <el-table :data="list" border style="width:100%">
      <el-table-column prop="id" label="编号" width="80" />
      <el-table-column prop="itemId" label="启事ID" width="90" />
      <el-table-column prop="claimantId" label="申请人ID" width="100" />
      <el-table-column prop="featureDesc" label="认领凭证" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }"><el-tag :type="tagType(row.status)">{{ statusText(row.status) }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 'pending'">
            <el-button type="success" size="small" @click="audit(row, 'approved')">通过</el-button>
            <el-button type="danger" size="small" @click="audit(row, 'rejected')">驳回</el-button>
          </template>
          <span v-else>已处理</span>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination background layout="prev, pager, next" :total="total" :page-size="query.pageSize" v-model:current-page="query.pageNum" @current-change="loadData" style="justify-content:center;margin-top:16px" />
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getClaimList, auditClaim } from '../api'
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10 })
const statusText = s => ({ pending: '待审核', approved: '已通过', rejected: '已驳回' }[s] || s)
const tagType = s => ({ pending: 'warning', approved: 'success', rejected: 'danger' }[s] || 'info')
const loadData = async () => {
  const data = await getClaimList(query)
  list.value = data?.records || []
  total.value = data?.total || 0
}
const audit = async (row, result) => {
  try {
    const { value } = await ElMessageBox.prompt('请输入审核意见', result === 'approved' ? '通过审核' : '驳回申请', { inputValue: '' })
    await auditClaim(row.id, { result, opinion: value || '' })
    ElMessage.success('审核完成')
    loadData()
  } catch (e) { /* 取消 */ }
}
onMounted(loadData)
</script>
