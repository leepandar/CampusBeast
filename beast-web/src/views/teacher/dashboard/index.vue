<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #e6f7ff"><el-icon :size="32" color="#1890ff"><User /></el-icon></div>
          <div class="stat-info"><div class="stat-value">{{ stats.studentCount || 0 }}</div><div class="stat-label">学生人数</div></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #f6ffed"><el-icon :size="32" color="#52c41a"><Star /></el-icon></div>
          <div class="stat-info"><div class="stat-value">{{ stats.totalScore || 0 }}</div><div class="stat-label">总积分</div></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #fff7e6"><el-icon :size="32" color="#fa8c16"><UserFilled /></el-icon></div>
          <div class="stat-info"><div class="stat-value">{{ stats.groupCount || 0 }}</div><div class="stat-label">小组数</div></div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #fff0f6"><el-icon :size="32" color="#eb2f96"><ShoppingCart /></el-icon></div>
          <div class="stat-info"><div class="stat-value">{{ stats.shopOrders || 0 }}</div><div class="stat-label">小卖部订单</div></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card>
          <template #header><span>积分排行榜 Top 10</span></template>
          <el-table :data="rankList" stripe>
            <el-table-column type="index" label="排名" width="60" />
            <el-table-column prop="studentName" label="学生" />
            <el-table-column prop="totalScore" label="总积分" />
            <el-table-column prop="weekScore" label="本周积分" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header><span>快捷操作</span></template>
          <div class="quick-actions">
            <el-button type="primary" @click="router.push('/teacher/scoring')">课堂加分</el-button>
            <el-button @click="router.push('/screen/rollcall/1')">随机点名</el-button>
            <el-button @click="router.push('/screen/timer')">计时器</el-button>
            <el-button @click="router.push('/screen/wheel/1')">大转盘</el-button>
            <el-button @click="router.push('/teacher/report')">成长报表</el-button>
            <el-button @click="router.push('/teacher/shop')">小卖部</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { User, Star, UserFilled, ShoppingCart } from '@element-plus/icons-vue'
import { scoreApi } from '../../../api'

const router = useRouter()
const stats = ref({ studentCount: 0, totalScore: 0, groupCount: 0, shopOrders: 0 })
const rankList = ref<any[]>([])

onMounted(async () => {
  try {
    const res: any = await scoreApi.overview(1)
    if (res.data) {
      stats.value.studentCount = res.data.studentCount || 0
      stats.value.totalScore = res.data.totalScore || 0
      stats.value.groupCount = res.data.groupCount || 0
      rankList.value = res.data.topStudents || []
    }
  } catch { /* 首次加载可能没有数据 */ }
})
</script>

<style scoped>
.stat-card { display: flex; align-items: center; }
.stat-card :deep(.el-card__body) { display: flex; align-items: center; gap: 16px; padding: 20px; width: 100%; }
.stat-icon { width: 64px; height: 64px; border-radius: 12px; display: flex; align-items: center; justify-content: center; }
.stat-value { font-size: 28px; font-weight: bold; }
.stat-label { color: #999; font-size: 14px; }
.quick-actions { display: flex; flex-wrap: wrap; gap: 12px; }
</style>
