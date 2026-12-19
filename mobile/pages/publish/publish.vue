<template>
  <view class="page">
    <view class="form">
      <view class="item"><text class="label">标题</text><input v-model="form.title" class="input" placeholder="如：校园卡丢失" /></view>
      <view class="item"><text class="label">类型</text>
        <radio-group @change="e => form.type = e.detail.value">
          <label class="radio"><radio value="lost" :checked="form.type==='lost'" />失物</label>
          <label class="radio"><radio value="found" :checked="form.type==='found'" />招领</label>
        </radio-group>
      </view>
      <picker mode="selector" :range="categoryNames" @change="onCategoryChange">
        <view class="item"><text class="label">分类</text><view class="picker">{{ categoryNames[categoryIndex] || '请选择' }}</view></view>
      </picker>
      <view class="item"><text class="label">地点</text><input v-model="form.location" class="input" placeholder="丢失/拾获地点" /></view>
      <view class="item item-desc"><text class="label">描述</text><textarea v-model="form.description" class="textarea" placeholder="物品特征描述" /></view>
      <button class="btn" :loading="loading" @click="submit">发布启事</button>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { get, post } from '../../utils/request'

const loading = ref(false)
const categories = ref([])
const categoryNames = ref([])
const categoryIndex = ref(-1)
const form = reactive({ title: '', type: 'lost', categoryId: null, location: '', description: '', imageUrl: '' })
const onCategoryChange = e => {
  categoryIndex.value = Number(e.detail.value)
  form.categoryId = categories.value[categoryIndex.value].id
}
const submit = async () => {
  if (!form.title) { uni.showToast({ icon: 'none', title: '请输入标题' }); return }
  loading.value = true
  try {
    await post('/item', form)
    uni.showToast({ title: '发布成功' })
    setTimeout(() => uni.switchTab({ url: '/pages/index/index' }), 600)
  } finally { loading.value = false }
}
onLoad(async () => {
  categories.value = await get('/category/list') || []
  categoryNames.value = categories.value.map(c => c.name)
})
</script>

<style scoped>
.form { background: #fff; margin: 20rpx; border-radius: 16rpx; padding: 20rpx 28rpx; }
.item { display: flex; align-items: center; min-height: 96rpx; border-bottom: 1rpx solid #f0f0f0; }
.item-desc { align-items: flex-start; padding: 20rpx 0; }
.label { width: 120rpx; color: #666; font-size: 28rpx; flex-shrink: 0; }
.item-desc .label { line-height: 44rpx; padding-top: 28rpx; }
.input { flex: 1; font-size: 28rpx; height: 80rpx; }
.textarea { flex: 1; min-width: 0; box-sizing: border-box; font-size: 28rpx; height: 160rpx; line-height: 44rpx; padding: 18rpx 0; }
.picker { font-size: 28rpx; color: #333; }
.radio { font-size: 28rpx; margin-right: 40rpx; }
.btn { background: #2F5496; color: #fff; border-radius: 12rpx; font-size: 30rpx; margin-top: 32rpx; }
</style>
