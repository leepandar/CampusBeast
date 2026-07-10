<template>
  <div class="rollcall">
    <h1 class="title">🎯 随机点名</h1>
    <div class="name-display" :class="{ spinning: isSpinning }">
      <span class="name">{{ displayName }}</span>
    </div>
    <div class="controls">
      <van-button type="primary" size="large" @click="startRoll" :disabled="isSpinning">开始</van-button>
      <van-button size="large" @click="stopRoll" :disabled="!isSpinning">停止</van-button>
    </div>
    <div class="history" v-if="calledNames.length > 0">
      <h3>已点名 ({{ calledNames.length }}/{{ students.length }})</h3>
      <div class="tags">
        <van-tag v-for="name in calledNames" :key="name" size="large" type="primary" style="margin: 4px">{{ name }}</van-tag>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { toolApi } from '../../../api'

const route = useRoute()
const students = ref<any[]>([])
const displayName = ref('准备')
const isSpinning = ref(false)
const calledNames = ref<string[]>([])
let timer: number

async function loadStudents() {
  try {
    const res: any = await toolApi.students(Number(route.params.classId))
    students.value = res.data || []
  } catch {}
}

function startRoll() {
  if (students.value.length === 0) return
  isSpinning.value = true
  timer = window.setInterval(() => {
    const available = students.value.filter(s => !calledNames.value.includes(s.name))
    const pool = available.length > 0 ? available : students.value
    displayName.value = pool[Math.floor(Math.random() * pool.length)].name
  }, 80)
}

function stopRoll() {
  clearInterval(timer)
  isSpinning.value = false
  if (!calledNames.value.includes(displayName.value)) {
    calledNames.value.push(displayName.value)
  }
}

onMounted(loadStudents)
</script>

<style scoped>
.title { text-align: center; font-size: 36px; margin-bottom: 32px; color: #409eff; }
.name-display { text-align: center; margin: 40px 0; }
.name { font-size: 96px; font-weight: bold; color: #fff; text-shadow: 0 0 20px rgba(64,158,255,0.5); }
.spinning .name { animation: pulse 0.3s infinite; }
@keyframes pulse { 0%, 100% { opacity: 1; } 50% { opacity: 0.7; } }
.controls { display: flex; justify-content: center; gap: 16px; }
.history { margin-top: 32px; }
.history h3 { color: #aaa; margin-bottom: 12px; }
.tags { display: flex; flex-wrap: wrap; gap: 4px; }
</style>
