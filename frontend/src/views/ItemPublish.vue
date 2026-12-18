<template>
  <el-card style="max-width:700px">
    <template #header>发布启事</template>
    <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
      <el-form-item label="标题" prop="title"><el-input v-model="form.title" placeholder="如：校园卡丢失 / 拾到蓝牙耳机" /></el-form-item>
      <el-form-item label="类型" prop="type">
        <el-radio-group v-model="form.type"><el-radio-button value="lost">失物</el-radio-button><el-radio-button value="found">招领</el-radio-button></el-radio-group>
      </el-form-item>
      <el-form-item label="分类"><el-select v-model="form.categoryId" placeholder="请选择" style="width:100%"><el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" /></el-select></el-form-item>
      <el-form-item label="地点"><el-input v-model="form.location" placeholder="丢失/拾获地点" /></el-form-item>
      <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="4" placeholder="物品特征描述" /></el-form-item>
      <el-form-item label="图片"><el-input v-model="form.imageUrl" placeholder="图片地址（可选）" /></el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="loading" @click="submit">发布</el-button>
        <el-button @click="reset">重置</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { publishItem, getCategories } from '../api'

const formRef = ref()
const loading = ref(false)
const categories = ref([])
const form = reactive({ title: '', type: 'lost', categoryId: null, location: '', description: '', imageUrl: '' })
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }]
}
const submit = () => {
  formRef.value.validate(async valid => {
    if (!valid) return
    loading.value = true
    try { await publishItem(form); ElMessage.success('发布成功'); reset() } finally { loading.value = false }
  })
}
const reset = () => { formRef.value?.resetFields(); Object.assign(form, { title: '', type: 'lost', categoryId: null, location: '', description: '', imageUrl: '' }) }
onMounted(async () => { categories.value = await getCategories() })
</script>
