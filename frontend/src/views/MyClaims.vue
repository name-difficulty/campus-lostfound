<template>
  <el-card>
    <template #header>我的认领申请</template>
    <el-table :data="list" border style="width:100%">
      <el-table-column prop="id" label="编号" width="80" />
      <el-table-column prop="itemId" label="启事ID" width="90" />
      <el-table-column prop="featureDesc" label="认领凭证" />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }"><el-tag :type="tagType(row.status)">{{ statusText(row.status) }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" width="170" />
      <el-table-column label="操作" width="130">
        <template #default="{ row }">
          <el-button v-if="row.status === 'querying'" type="primary" size="small" @click="openFollowup(row)">查看并回复</el-button>
          <el-button v-else link type="primary" size="small" @click="openFollowup(row)">追问记录</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination background layout="prev, pager, next" :total="total" :page-size="query.pageSize" v-model:current-page="query.pageNum" @current-change="loadData" style="justify-content:center;margin-top:16px" />

    <el-dialog v-model="dialogVisible" :title="`认领申请 #${current?.id ?? ''} 追问记录`" width="580px">
      <div v-if="current" class="brief">
        <span>认领凭证：{{ current.featureDesc }}</span>
        <el-tag :type="tagType(current.status)" size="small">{{ statusText(current.status) }}</el-tag>
      </div>
      <div v-if="followups.length === 0" class="empty-tip">暂无追问记录</div>
      <div v-for="f in followups" :key="f.id" class="fu-item">
        <div class="fu-line">
          <el-tag type="warning" size="small">审核者追问</el-tag>
          <span class="fu-text">{{ f.question }}</span>
          <span class="fu-time">{{ fmt(f.createTime) }}</span>
        </div>
        <div v-if="f.reply" class="fu-line reply">
          <el-tag type="success" size="small">我的回复</el-tag>
          <span class="fu-text">{{ f.reply }}</span>
          <span class="fu-time">{{ fmt(f.replyTime) }}</span>
        </div>
        <div v-else class="fu-line">
          <el-tag type="info" size="small">待回复</el-tag>
        </div>
      </div>

      <template v-if="pendingFollowup">
        <el-divider content-position="left">回复追问</el-divider>
        <el-input v-model="replyText" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="请针对管理员的追问补充说明（500 字以内）" />
        <div style="text-align:right;margin-top:12px">
          <el-button type="primary" :loading="sending" @click="sendReply">提交回复</el-button>
        </div>
      </template>
      <el-alert v-else-if="current && current.status === 'querying'" type="info" :closable="false" title="追问已回复，请等待管理员继续审核" style="margin-top:16px" />
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMyClaims, getClaimFollowups, replyFollowup } from '../api'
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10 })
const statusText = s => ({ pending: '待审核', querying: '待回复追问', approved: '已通过', rejected: '已驳回' }[s] || s)
const tagType = s => ({ pending: 'warning', querying: 'primary', approved: 'success', rejected: 'danger' }[s] || 'info')
const fmt = t => (t ? String(t).replace('T', ' ').slice(0, 16) : '')

const dialogVisible = ref(false)
const current = ref(null)
const followups = ref([])
const replyText = ref('')
const sending = ref(false)
const pendingFollowup = computed(() =>
  current.value?.status === 'querying' ? followups.value.find(f => !f.reply) : null
)

const loadData = async () => {
  const data = await getMyClaims(query)
  list.value = data?.records || []
  total.value = data?.total || 0
}
const loadFollowups = async id => {
  try {
    followups.value = (await getClaimFollowups(id)) || []
  } catch (e) {
    followups.value = []
  }
}
const openFollowup = async row => {
  current.value = row
  replyText.value = ''
  followups.value = []
  dialogVisible.value = true
  await loadFollowups(row.id)
}
const sendReply = async () => {
  const reply = replyText.value.trim()
  if (!reply) {
    ElMessage.warning('请输入回复内容')
    return
  }
  if (!pendingFollowup.value) return
  sending.value = true
  try {
    await replyFollowup(pendingFollowup.value.id, { reply })
    ElMessage.success('回复成功，请等待管理员继续审核')
    replyText.value = ''
    await loadFollowups(current.value.id)
    await loadData()
    const fresh = list.value.find(c => c.id === current.value.id)
    if (fresh) current.value = fresh
  } catch (e) { /* 错误已统一提示 */ } finally {
    sending.value = false
  }
}
onMounted(loadData)
</script>

<style scoped>
.brief { display: flex; justify-content: space-between; align-items: center; gap: 12px; padding: 10px 12px; background: #f7f8fa; border-radius: 6px; margin-bottom: 12px; font-size: 13px; color: #606266; }
.empty-tip { color: #909399; font-size: 13px; text-align: center; padding: 16px 0; }
.fu-item { border: 1px solid #ebeef5; border-radius: 6px; padding: 10px 12px; margin-bottom: 10px; }
.fu-line { display: flex; align-items: flex-start; gap: 8px; padding: 4px 0; font-size: 13px; }
.fu-line.reply { border-top: 1px dashed #ebeef5; margin-top: 6px; padding-top: 8px; }
.fu-text { flex: 1; color: #303133; word-break: break-all; line-height: 1.5; }
.fu-time { color: #909399; font-size: 12px; white-space: nowrap; }
</style>
