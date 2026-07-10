<template>
  <div class="lottery-page">
    <van-nav-bar title="幸运抽奖" />
    <div class="coin-bar">
      <van-icon name="gold-coin-o" /> 我的班币: <strong>{{ myCoin }}</strong>
    </div>
    <div class="lottery-list">
      <div v-for="config in configs" :key="config.id" class="lottery-card">
        <h3>{{ config.name }}</h3>
        <p>消耗 {{ config.cost }} 班币</p>
        <van-button type="primary" block @click="draw(config)" :disabled="myCoin < config.cost">
          立即抽奖
        </van-button>
      </div>
    </div>
    <van-empty v-if="configs.length === 0" description="暂无抽奖活动" />

    <van-dialog v-model:show="showResult" title="🎉 恭喜获得" :showConfirmButton="false">
      <div class="prize-result">
        <div class="prize-icon">🎁</div>
        <h2>{{ prizeName }}</h2>
      </div>
    </van-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useUserStore } from '../../../stores/user'
import { lotteryApi } from '../../../api'
import { showToast } from 'vant'

const userStore = useUserStore()
const configs = ref<any[]>([])
const myCoin = ref(0)
const showResult = ref(false)
const prizeName = ref('')

async function loadConfigs() {
  try {
    const res: any = await lotteryApi.configs(1)
    configs.value = (res.data || []).filter((c: any) => c.enabled)
  } catch {}
}

async function draw(config: any) {
  try {
    const res: any = await lotteryApi.draw({ configId: config.id, studentId: userStore.userInfo?.id || 0 })
    prizeName.value = res.data?.prizeName || '神秘奖品'
    myCoin.value -= config.cost
    showResult.value = true
  } catch {}
}

onMounted(loadConfigs)
</script>

<style scoped>
.coin-bar { padding: 12px 16px; background: #fff7e6; text-align: center; }
.coin-bar strong { color: #fa8c16; font-size: 18px; }
.lottery-list { padding: 16px; }
.lottery-card { background: #fff; border-radius: 12px; padding: 20px; margin-bottom: 12px; text-align: center; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.prize-result { text-align: center; padding: 32px; }
.prize-icon { font-size: 64px; }
</style>
