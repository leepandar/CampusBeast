<template>
  <div class="screen-layout">
    <div class="screen-toolbar">
      <router-link to="/teacher/tools" class="back-btn">← 返回</router-link>
      <span class="screen-title">课堂工具箱</span>
      <span class="screen-time">{{ currentTime }}</span>
    </div>
    <div class="screen-content">
      <router-view />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

const currentTime = ref('')
let timer: number

function updateTime() {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

onMounted(() => {
  updateTime()
  timer = window.setInterval(updateTime, 1000)
})

onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.screen-layout { width: 100vw; height: 100vh; background: #1a1a2e; color: #fff; display: flex; flex-direction: column; }
.screen-toolbar { display: flex; align-items: center; justify-content: space-between; padding: 12px 24px; background: rgba(255,255,255,0.05); }
.back-btn { color: #409eff; text-decoration: none; font-size: 14px; }
.screen-title { font-size: 18px; font-weight: bold; }
.screen-time { font-size: 14px; color: #aaa; }
.screen-content { flex: 1; overflow: auto; padding: 24px; }
</style>
