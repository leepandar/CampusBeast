<template>
  <div class="egg-page">
    <h1 class="title">🥚 砸金蛋</h1>
    <p class="subtitle">点击金蛋砸开看看有什么惊喜！</p>
    <div class="eggs">
      <div v-for="i in 6" :key="i" class="egg" :class="{ broken: brokenEggs.includes(i) }" @click="breakEgg(i)">
        <span class="egg-icon">{{ brokenEggs.includes(i) ? '🎁' : '🥚' }}</span>
        <span class="prize" v-if="brokenEggs.includes(i)">{{ prizes[i - 1] }}</span>
      </div>
    </div>
    <van-button type="warning" style="margin-top: 24px" @click="reset">重新开始</van-button>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const prizePool = ['积分+5', '积分+3', '班币+10', '谢谢参与', '积分+2', '神秘礼物']
const prizes = ref([...prizePool].sort(() => Math.random() - 0.5))
const brokenEggs = ref<number[]>([])

function breakEgg(i: number) {
  if (brokenEggs.value.includes(i)) return
  brokenEggs.value.push(i)
}

function reset() {
  brokenEggs.value = []
  prizes.value = [...prizePool].sort(() => Math.random() - 0.5)
}
</script>

<style scoped>
.title { text-align: center; font-size: 36px; color: #ffd700; }
.subtitle { text-align: center; color: #aaa; margin: 12px 0 32px; }
.eggs { display: flex; justify-content: center; gap: 24px; flex-wrap: wrap; }
.egg { width: 120px; height: 150px; background: linear-gradient(135deg, #ffd700, #ff8c00); border-radius: 50% 50% 50% 50% / 60% 60% 40% 40%; display: flex; flex-direction: column; align-items: center; justify-content: center; cursor: pointer; transition: all 0.3s; }
.egg:hover { transform: scale(1.1); }
.egg-icon { font-size: 48px; }
.prize { color: #fff; font-size: 14px; margin-top: 8px; font-weight: bold; }
.broken { background: linear-gradient(135deg, #667eea, #764ba2); }
</style>
