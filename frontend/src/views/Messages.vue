<template>
  <el-card>
    <template #header>消息中心</template>
    <div class="msg-list">
      <div v-for="msg in list" :key="msg.id" class="msg-item" @click="read(msg)">
        <el-icon><Bell /></el-icon>
        <div>
          <strong>{{ msg.title }}</strong>
          <span v-if="msg.isRead === 0" class="dot">未读</span>
          <p>{{ msg.content }}</p>
          <small>{{ msg.createTime }}</small>
        </div>
      </div>
      <el-empty v-if="list.length === 0" description="暂无消息" />
    </div>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMessages, markMessageRead } from '../api'
const list = ref([])
const load = async () => { list.value = await getMessages() || [] }
const read = async msg => {
  if (msg.isRead === 0) { await markMessageRead(msg.id); msg.isRead = 1 }
}
onMounted(load)
</script>

<style scoped>
.msg-item { display: flex; gap: 12px; padding: 14px; border-bottom: 1px solid #eee; cursor: pointer; }
.msg-item:hover { background: #f9f9f9; }
.msg-item p { margin: 6px 0; color: #555; }
.dot { color: #f56c6c; font-size: 12px; margin-left: 8px; }
small { color: #999; }
</style>
