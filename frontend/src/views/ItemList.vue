<template>
  <div>
    <el-card>
      <el-form :inline="true" :model="query">
        <el-form-item label="关键词"><el-input v-model="query.title" placeholder="物品名称" clearable /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.type" placeholder="全部" clearable style="width:120px">
            <el-option label="失物" value="lost" /><el-option label="招领" value="found" />
          </el-select>
        </el-form-item>
        <el-form-item><el-button type="primary" @click="handleSearch">搜索</el-button></el-form-item>
      </el-form>
    </el-card>
    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="6" v-for="item in list" :key="item.id" style="margin-bottom:16px">
        <ItemCard :item="item" @detail="goDetail" />
      </el-col>
    </el-row>
    <el-pagination background layout="prev, pager, next" :total="total" :page-size="query.pageSize" v-model:current-page="query.pageNum" @current-change="loadData" style="justify-content:center" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getItemList } from '../api'
import ItemCard from '../components/ItemCard.vue'

const router = useRouter()
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 8, title: '', type: '' })
const loadData = async () => {
  const data = await getItemList(query)
  list.value = data?.records || []
  total.value = data?.total || 0
}
const handleSearch = () => { query.pageNum = 1; loadData() }
const goDetail = id => router.push(`/item/${id}`)
onMounted(loadData)
</script>
