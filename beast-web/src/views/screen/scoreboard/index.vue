<template>
  <div class="scoreboard">
    <h1 class="title">🏆 积分排行榜</h1>
    <div class="rank-list">
      <div v-for="(item, index) in rankList" :key="item.studentId" class="rank-item" :class="'top-' + (index + 1)">
        <span class="rank-num">{{ index < 3 ? ['🥇','🥈','🥉'][index] : index + 1 }}</span>
        <span class="rank-name">{{ item.studentName }}</span>
        <div class="rank-bar">
          <div class="bar-fill" :style="{ width: (item.totalScore / maxScore * 100) + '%' }"></div>
        </div>
        <span class="rank-score">{{ item.totalScore }}</span>
      </div>
    </div>
    <van-empty v-if="rankList.length === 0" description="暂无数据" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { scoreApi } from '../../../api'

const route = useRoute()
const rankList = ref<any[]>([])
const maxScore = computed(() => rankList.value.length > 0 ? rankList.value[0].totalScore : 1)

onMounted(async () => {
  try {
    const res: any = await scoreApi.overview(Number(route.params.classId))
    rankList.value = res.data?.topStudents || []
  } catch {}
  // 自动刷新
  setInterval(async () => {
    try {
      const res: any = await scoreApi.overview(Number(route.params.classId))
      rankList.value = res.data?.topStudents || []
    } catch {}
  }, 30000)
})
</script>

<style scoped>
.title { text-align: center; font-size: 36px; margin-bottom: 32px; color: #ffd700; }
.rank-item { display: flex; align-items: center; padding: 12px 24px; margin: 8px 0; background: rgba(255,255,255,0.05); border-radius: 12px; }
.rank-num { font-size: 24px; width: 48px; text-align: center; }
.rank-name { font-size: 18px; width: 120px; }
.rank-bar { flex: 1; height: 24px; background: rgba(255,255,255,0.1); border-radius: 12px; margin: 0 16px; overflow: hidden; }
.bar-fill { height: 100%; background: linear-gradient(90deg, #ffd700, #ff6b35); border-radius: 12px; transition: width 0.5s; }
.rank-score { font-size: 24px; font-weight: bold; color: #ffd700; width: 60px; text-align: right; }
.top-1 { background: rgba(255,215,0,0.15); }
.top-2 { background: rgba(192,192,192,0.1); }
.top-3 { background: rgba(205,127,50,0.1); }
</style>
