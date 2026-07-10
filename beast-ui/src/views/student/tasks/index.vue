<template>
  <div class="tasks-page">
    <van-nav-bar title="我的任务" />
    <van-tabs v-model:active="activeTab">
      <van-tab title="进行中">
        <van-empty v-if="pendingTasks.length === 0" description="暂无任务" />
        <van-cell-group v-for="task in pendingTasks" :key="task.id" inset style="margin-top: 8px">
          <van-cell :title="task.title" :label="task.description" :value="task.score + '分'" />
          <van-cell>
            <van-button type="primary" size="small" block @click="submitTask(task.id)">完成任务</van-button>
          </van-cell>
        </van-cell-group>
      </van-tab>
      <van-tab title="已完成">
        <van-empty v-if="completedTasks.length === 0" description="暂无已完成任务" />
        <van-cell v-for="task in completedTasks" :key="task.id" :title="task.title" :label="'已完成 +'+task.score+'分'" icon="success" />
      </van-tab>
    </van-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../../../stores/user'
import { taskApi } from '../../../api'
import { showToast } from 'vant'

const userStore = useUserStore()
const activeTab = ref(0)
const tasks = ref<any[]>([])

const pendingTasks = computed(() => tasks.value.filter(t => t.status !== 'COMPLETED'))
const completedTasks = computed(() => tasks.value.filter(t => t.status === 'COMPLETED'))

async function loadTasks() {
  try {
    const res: any = await taskApi.myTasks(userStore.userInfo?.id || 0)
    tasks.value = res.data || []
  } catch {}
}

async function submitTask(taskId: number) {
  try {
    await taskApi.submit(taskId)
    showToast('任务完成！')
    loadTasks()
  } catch {}
}

onMounted(loadTasks)
</script>
