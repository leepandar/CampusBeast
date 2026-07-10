<template>
  <div class="student-home">
    <van-nav-bar title="我的首页" />
    <div class="home-header">
      <div class="avatar-area">
        <van-image round width="64" height="64" :src="beast?.avatar || ''">
          <template #error><div class="beast-emoji">{{ beast?.icon || '🐾' }}</div></template>
        </van-image>
        <h3>{{ beast?.name || '我的神兽' }}</h3>
        <van-tag type="warning">Lv.{{ beast?.level || 1 }}</van-tag>
      </div>
    </div>
    <van-cell-group inset style="margin-top: 16px">
      <van-cell title="我的积分" :value="String(myScore)" icon="star-o" />
      <van-cell title="我的班币" :value="String(myCoin)" icon="gold-coin-o" />
      <van-cell title="今日任务" :value="`${completedTasks}/${totalTasks}`" icon="todo-list-o" is-link @click="router.push('/student/tasks')" />
    </van-cell-group>
    <van-grid :column-num="3" :border="false" style="margin-top: 16px">
      <van-grid-item icon="shopping-cart-o" text="小卖部" @click="router.push('/student/shop')" />
      <van-grid-item icon="gift-o" text="抽奖" @click="router.push('/student/lottery')" />
      <van-grid-item icon="bookmark-o" text="故事" @click="router.push('/student/story')" />
    </van-grid>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../../stores/user'
import { beastApi, taskApi } from '../../../api'

const router = useRouter()
const userStore = useUserStore()
const beast = ref<any>(null)
const myScore = ref(0)
const myCoin = ref(0)
const completedTasks = ref(0)
const totalTasks = ref(0)

onMounted(async () => {
  const studentId = userStore.userInfo?.id || 0
  try {
    const bRes: any = await beastApi.my(studentId)
    beast.value = bRes.data
    myScore.value = bRes.data?.score || 0
    myCoin.value = bRes.data?.coin || 0
  } catch {}
  try {
    const tRes: any = await taskApi.myTasks(studentId)
    const tasks = tRes.data || []
    totalTasks.value = tasks.length
    completedTasks.value = tasks.filter((t: any) => t.status === 'COMPLETED').length
  } catch {}
})
</script>

<style scoped>
.home-header { text-align: center; padding: 24px 0; background: linear-gradient(135deg, #667eea, #764ba2); color: #fff; }
.avatar-area { display: flex; flex-direction: column; align-items: center; gap: 8px; }
.beast-emoji { font-size: 40px; display: flex; align-items: center; justify-content: center; width: 100%; height: 100%; background: #f5f5f5; border-radius: 50%; }
</style>
