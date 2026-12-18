<template>
  <el-card v-loading="loading">
    <template #header>
      <span>{{ item.title }} <el-tag :type="item.type === 'found' ? 'success' : 'warning'">{{ item.type === 'found' ? '招领' : '失物' }}</el-tag></span>
    </template>
    <el-descriptions :column="2" border>
      <el-descriptions-item label="分类">{{ categoryName }}</el-descriptions-item>
      <el-descriptions-item label="地点">{{ item.location || '-' }}</el-descriptions-item>
      <el-descriptions-item label="发生时间">{{ item.happenTime || '-' }}</el-descriptions-item>
      <el-descriptions-item label="状态">{{ statusText(item.status) }}</el-descriptions-item>
      <el-descriptions-item label="描述" :span="2">{{ item.description || '-' }}</el-descriptions-item>
    </el-descriptions>
    <div v-if="item.type === 'found' && item.status === 'online'" style="margin-top:20px">
      <el-button type="primary" @click="openClaim">我要认领</el-button>
    </div>
  </el-card>

  <el-dialog v-model="claimVisible" title="提交认领申请">
    <el-form :model="claimForm" label-width="100px">
      <el-form-item label="物品特征"><el-input v-model="claimForm.featureDesc" type="textarea" placeholder="请描述物品特征作为认领凭证" /></el-form-item>
      <el-form-item label="联系方式"><el-input v-model="claimForm.contactInfo" placeholder="手机号或微信" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="claimVisible = false">取消</el-button>
      <el-button type="primary" @click="submitClaim">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getItemDetail, getCategories, submitClaim as submitClaimApi } from '../api'

const route = useRoute()
const item = ref({})
const categories = ref([])
const loading = ref(false)
const claimVisible = ref(false)
const claimForm = reactive({ itemId: null, featureDesc: '', contactInfo: '' })
const statusText = s => ({ online: '展示中', pending: '待审核', offline: '已下架', claimed: '已认领' }[s] || s)
const categoryName = computed(() => categories.value.find(c => c.id === item.value.categoryId)?.name || item.value.categoryName || item.value.categoryId || '-')
const load = async () => {
  loading.value = true
  try {
    const [detail, cats] = await Promise.all([getItemDetail(route.params.id), getCategories()])
    item.value = detail
    categories.value = cats || []
  } finally { loading.value = false }
}
const openClaim = () => {
  claimForm.itemId = item.value.id
  claimForm.featureDesc = ''
  claimForm.contactInfo = ''
  claimVisible.value = true
}
const submitClaim = async () => {
  await submitClaimApi(claimForm)
  ElMessage.success('认领申请已提交，请等待审核')
  claimVisible.value = false
  load()
}
onMounted(load)
</script>
