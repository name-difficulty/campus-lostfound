<template>
  <el-card>
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center">
        <span>分类管理</span>
        <el-button type="primary" size="small" @click="add">新增分类</el-button>
      </div>
    </template>
    <el-table :data="list" border>
      <el-table-column prop="id" label="编号" width="100" />
      <el-table-column prop="name" label="分类名称" />
      <el-table-column prop="sort" label="排序" width="100" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }"><el-button type="danger" size="small" @click="remove(row.id)">删除</el-button></template>
      </el-table-column>
    </el-table>
  </el-card>
  <el-dialog v-model="visible" title="新增分类">
    <el-form :model="form" label-width="90px"><el-form-item label="名称"><el-input v-model="form.name" /></el-form-item><el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item></el-form>
    <template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" @click="save">确定</el-button></template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategories, addCategory, deleteCategory } from '../api'
const list = ref([])
const visible = ref(false)
const form = reactive({ name: '', sort: 0 })
const load = async () => { list.value = await getCategories() || [] }
const add = () => { form.name = ''; form.sort = 0; visible.value = true }
const save = async () => { await addCategory({ ...form }); ElMessage.success('新增成功'); visible.value = false; load() }
const remove = async id => {
  try { await ElMessageBox.confirm('确定删除该分类？', '提示'); await deleteCategory(id); ElMessage.success('已删除'); load() } catch (e) {}
}
onMounted(load)
</script>
