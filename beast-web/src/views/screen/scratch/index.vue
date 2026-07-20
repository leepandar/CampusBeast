<template>
  <div class="scratch-page">
    <h1 class="title">🎫 刮刮卡</h1>
    <p class="subtitle">用鼠标在卡片上刮开查看奖品</p>
    <div class="scratch-area">
      <canvas ref="canvasRef" width="300" height="200" @mousedown="startScratch" @mousemove="scratch" @mouseup="endScratch"></canvas>
      <div class="prize-under">{{ prize }}</div>
    </div>
    <van-button type="warning" style="margin-top: 24px" @click="reset">再来一次</van-button>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

const prizePool = ['积分+5', '班币+10', '积分+3', '谢谢参与', '神秘礼物', '积分+2']
const prize = ref(prizePool[Math.floor(Math.random() * prizePool.length)])
const canvasRef = ref<HTMLCanvasElement>()
let isScratching = false
let ctx: CanvasRenderingContext2D | null = null

function initCanvas() {
  if (!canvasRef.value) return
  ctx = canvasRef.value.getContext('2d')
  if (!ctx) return
  ctx.fillStyle = '#c0c0c0'
  ctx.fillRect(0, 0, 300, 200)
  ctx.fillStyle = '#666'
  ctx.font = '20px sans-serif'
  ctx.fillText('刮开这里', 100, 110)
}

function startScratch() { isScratching = true }
function endScratch() { isScratching = false }

function scratch(e: MouseEvent) {
  if (!isScratching || !ctx || !canvasRef.value) return
  const rect = canvasRef.value.getBoundingClientRect()
  const x = e.clientX - rect.left
  const y = e.clientY - rect.top
  ctx.globalCompositeOperation = 'destination-out'
  ctx.beginPath()
  ctx.arc(x, y, 20, 0, Math.PI * 2)
  ctx.fill()
}

function reset() {
  prize.value = prizePool[Math.floor(Math.random() * prizePool.length)]
  initCanvas()
}

onMounted(initCanvas)
</script>

<style scoped>
.title { text-align: center; font-size: 36px; color: #eb2f96; }
.subtitle { text-align: center; color: #aaa; margin: 12px 0 32px; }
.scratch-area { position: relative; width: 300px; height: 200px; margin: 0 auto; }
.scratch-area canvas { position: absolute; top: 0; left: 0; cursor: pointer; border-radius: 12px; }
.prize-under { width: 300px; height: 200px; background: linear-gradient(135deg, #667eea, #764ba2); border-radius: 12px; display: flex; align-items: center; justify-content: center; font-size: 32px; color: #ffd700; font-weight: bold; }
</style>
