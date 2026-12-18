<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="12"><el-card><template #header>启事类型分布</template><div ref="pieRef" style="height:300px"></div></el-card></el-col>
      <el-col :span="12"><el-card><template #header>认领审核统计</template><div ref="barRef" style="height:300px"></div></el-card></el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import { getItemList, getClaimList } from '../api'
const pieRef = ref()
const barRef = ref()
onMounted(async () => {
  const [items, claims] = await Promise.all([
    getItemList({ pageNum: 1, pageSize: 1000 }),
    getClaimList({ pageNum: 1, pageSize: 1000 })
  ])
  const itemList = items?.records || []
  const claimList = claims?.records || []
  const lost = itemList.filter(i => i.type === 'lost').length
  const found = itemList.filter(i => i.type === 'found').length
  const approved = claimList.filter(c => c.status === 'approved').length
  const rejected = claimList.filter(c => c.status === 'rejected').length
  const pending = claimList.filter(c => c.status === 'pending').length

  echarts.init(pieRef.value).setOption({
    tooltip: {},
    series: [{ type: 'pie', radius: '60%', data: [{ value: lost, name: '失物' }, { value: found, name: '招领' }] }]
  })
  echarts.init(barRef.value).setOption({
    tooltip: {},
    xAxis: { type: 'category', data: ['已通过', '已驳回', '待审核'] },
    yAxis: {},
    series: [{ type: 'bar', data: [approved, rejected, pending] }]
  })
})
</script>
