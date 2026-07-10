<template>
  <div class="detail-page">
    <van-nav-bar :title="child?.name || '孩子详情'" left-arrow @click-left="router.back()" />
    <div v-if="child" class="detail-content">
      <van-cell-group inset>
        <van-cell title="积分" :value="String(child.score || 0)" icon="star-o" />
        <van-cell title="班币" :value="String(child.coin || 0)" icon="gold-coin-o" />
      </van-cell-group>

      <h4 style="padding: 16px 16px 8px">神兽信息</h4>
      <van-cell-group inset v-if="beast">
        <van-cell :title="beast.name" :label="`等级 Lv.${beast.level}`" :value="beast.icon" />
      </van-cell-group>
      <van-empty v-else description="还没有神兽" />

      <h4 style="padding: 16px 16px 8px">成长记录</h4>
      <van-cell-group inset v-if="growthLogs.length > 0">
        <van-cell v-for="log in growthLogs" :key="log.id" :title="log.reason" :label="log.createdAt" :value="(log.value > 0 ? '+' : '') + log.value" />
      </van-cell-group>
      <van-empty v-else description="暂无成长记录" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { parentApi } from '../../../api'

const route = useRoute()
const router = useRouter()
const child = ref<any>(null)
const beast = ref<any>(null)
const growthLogs = ref<any[]>([])

onMounted(async () => {
  const studentId = Number(route.params.id)
  try {
    const res: any = await parentApi.childDetail(studentId)
    child.value = res.data
    const bRes: any = await parentApi.childBeast(studentId)
    beast.value = bRes.data
    const gRes: any = await parentApi.childGrowth(studentId)
    growthLogs.value = gRes.data || []
  } catch {}
})
</script>
