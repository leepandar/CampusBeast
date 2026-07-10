<template>
  <div class="timer-page">
    <h1 class="title">⏱️ 计时器</h1>
    <div class="time-display">{{ formatTime(remaining) }}</div>
    <div class="mode-switch">
      <van-button :type="mode === 'countdown' ? 'primary' : 'default'" @click="mode = 'countdown'">倒计时</van-button>
      <van-button :type="mode === 'stopwatch' ? 'primary' : 'default'" @click="mode = 'stopwatch'">正计时</van-button>
    </div>
    <div class="preset" v-if="mode === 'countdown'">
      <van-button v-for="s in presets" :key="s" @click="remaining = s; running = false">{{ s / 60 }}分钟</van-button>
    </div>
    <div class="controls">
      <van-button type="success" size="large" @click="start" :disabled="running">开始</van-button>
      <van-button type="warning" size="large" @click="pause" :disabled="!running">暂停</van-button>
      <van-button size="large" @click="reset">重置</van-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onUnmounted } from 'vue'

const mode = ref<'countdown' | 'stopwatch'>('countdown')
const remaining = ref(300)
const running = ref(false)
const presets = [60, 180, 300, 600, 900]
let timer: number
let initialTime = 300

function formatTime(seconds: number) {
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

function start() {
  running.value = true
  if (mode.value === 'countdown') initialTime = remaining.value
  timer = window.setInterval(() => {
    if (mode.value === 'countdown') {
      remaining.value--
      if (remaining.value <= 0) { remaining.value = 0; pause() }
    } else {
      remaining.value++
    }
  }, 1000)
}

function pause() { running.value = false; clearInterval(timer) }
function reset() { pause(); remaining.value = mode.value === 'countdown' ? 300 : 0 }

onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.title { text-align: center; font-size: 36px; margin-bottom: 24px; color: #52c41a; }
.time-display { text-align: center; font-size: 120px; font-weight: bold; color: #fff; font-family: monospace; margin: 32px 0; }
.mode-switch, .preset, .controls { display: flex; justify-content: center; gap: 12px; margin: 16px 0; }
</style>
