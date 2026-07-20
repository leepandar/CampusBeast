<template>
  <div class="exam-clock">
    <h1 class="title">🕐 考试时钟</h1>
    <div class="clock-display">{{ formatTime(remaining) }}</div>
    <div class="time-setting">
      <el-input-number v-model="hours" :min="0" :max="4" placeholder="时" />
      <span>:</span>
      <el-input-number v-model="minutes" :min="0" :max="59" placeholder="分" />
    </div>
    <div class="controls">
      <van-button type="success" size="large" @click="start" :disabled="running">开始考试</van-button>
      <van-button type="warning" size="large" @click="pause" :disabled="!running">暂停</van-button>
      <van-button size="large" @click="reset">重置</van-button>
    </div>
    <div class="warning" v-if="remaining <= 300 && remaining > 0 && running">
      ⚠️ 距离考试结束还有 {{ formatTime(remaining) }}
    </div>
    <div class="finished" v-if="remaining <= 0">
      🎉 考试结束！
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onUnmounted } from 'vue'

const hours = ref(2)
const minutes = ref(0)
const remaining = ref(7200)
const running = ref(false)
let timer: number

function formatTime(seconds: number) {
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  const s = seconds % 60
  return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

function start() {
  if (remaining <= 0) remaining.value = hours.value * 3600 + minutes.value * 60
  running.value = true
  timer = window.setInterval(() => {
    remaining.value--
    if (remaining.value <= 0) { remaining.value = 0; pause() }
  }, 1000)
}

function pause() { running.value = false; clearInterval(timer) }
function reset() { pause(); remaining.value = hours.value * 3600 + minutes.value * 60 }

onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.title { text-align: center; font-size: 36px; color: #409eff; }
.clock-display { text-align: center; font-size: 120px; font-weight: bold; color: #fff; font-family: monospace; margin: 32px 0; }
.time-setting { display: flex; justify-content: center; align-items: center; gap: 8px; margin: 16px 0; }
.controls { display: flex; justify-content: center; gap: 16px; margin: 24px 0; }
.warning { text-align: center; color: #ff4757; font-size: 24px; animation: blink 1s infinite; }
.finished { text-align: center; font-size: 48px; color: #ffd700; margin-top: 24px; }
@keyframes blink { 0%, 100% { opacity: 1; } 50% { opacity: 0.5; } }
</style>
