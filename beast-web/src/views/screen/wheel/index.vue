<template>
  <div class="wheel-page">
    <h1 class="title">🎡 大转盘</h1>
    <div class="wheel-container">
      <div class="wheel" :style="{ transform: `rotate(${rotation}deg)` }" ref="wheelRef">
        <div v-for="(item, i) in items" :key="i" class="wheel-item" :style="getItemStyle(i)">
          <span>{{ item }}</span>
        </div>
      </div>
      <div class="pointer">▼</div>
    </div>
    <div class="controls">
      <van-button type="primary" size="large" @click="spin" :disabled="spinning">开始转动</van-button>
    </div>
    <div class="result" v-if="result">
      <h2>🎉 {{ result }}</h2>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { toolApi } from '../../../api'

const route = useRoute()
const items = ref<string[]>([])
const rotation = ref(0)
const spinning = ref(false)
const result = ref('')

async function loadItems() {
  try {
    const res: any = await toolApi.students(Number(route.params.classId))
    items.value = (res.data || []).map((s: any) => s.name)
    if (items.value.length === 0) items.value = ['A', 'B', 'C', 'D', 'E', 'F']
  } catch { items.value = ['A', 'B', 'C', 'D', 'E', 'F'] }
}

function getItemStyle(index: number) {
  const angle = 360 / items.value.length
  return { transform: `rotate(${angle * index}deg)`, }
}

function spin() {
  spinning.value = true
  result.value = ''
  const extra = 360 * 5 + Math.random() * 360
  rotation.value += extra
  setTimeout(() => {
    const angle = 360 / items.value.length
    const idx = Math.floor((rotation.value % 360) / angle)
    result.value = items.value[idx % items.value.length]
    spinning.value = false
  }, 3000)
}

onMounted(loadItems)
</script>

<style scoped>
.title { text-align: center; font-size: 36px; margin-bottom: 24px; color: #eb2f96; }
.wheel-container { position: relative; width: 300px; height: 300px; margin: 0 auto; }
.wheel { width: 100%; height: 100%; border-radius: 50%; border: 4px solid #ffd700; position: relative; transition: transform 3s cubic-bezier(0.17, 0.67, 0.12, 0.99); background: #2c3e50; }
.wheel-item { position: absolute; width: 100%; text-align: center; top: 50%; transform-origin: 0 0; font-size: 16px; color: #fff; }
.pointer { position: absolute; top: -20px; left: 50%; transform: translateX(-50%); font-size: 32px; color: #ff4757; z-index: 10; }
.controls { display: flex; justify-content: center; margin-top: 24px; }
.result { text-align: center; margin-top: 24px; }
.result h2 { color: #ffd700; font-size: 48px; }
</style>
