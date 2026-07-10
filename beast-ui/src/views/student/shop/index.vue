<template>
  <div class="shop-page">
    <van-nav-bar title="小卖部" />
    <div class="coin-bar">
      <van-icon name="gold-coin-o" /> 我的班币: <strong>{{ myCoin }}</strong>
    </div>
    <van-grid :column-num="2" :gutter="10" style="padding: 10px">
      <van-grid-item v-for="item in items" :key="item.id">
        <div class="shop-item">
          <div class="item-icon">{{ item.icon || '🎁' }}</div>
          <h4>{{ item.name }}</h4>
          <p>{{ item.description }}</p>
          <div class="item-bottom">
            <span class="price">🪙 {{ item.price }}</span>
            <van-button type="warning" size="mini" @click="buyItem(item)" :disabled="myCoin < item.price">兑换</van-button>
          </div>
        </div>
      </van-grid-item>
    </van-grid>
    <van-empty v-if="items.length === 0" description="暂无商品" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useUserStore } from '../../../stores/user'
import { shopApi } from '../../../api'
import { showToast } from 'vant'

const userStore = useUserStore()
const items = ref<any[]>([])
const myCoin = ref(0)

async function loadItems() {
  try {
    const res: any = await shopApi.items(1)
    items.value = res.data || []
  } catch {}
}

async function buyItem(item: any) {
  try {
    await shopApi.buy({ itemId: item.id, studentId: userStore.userInfo?.id || 0 })
    myCoin.value -= item.price
    showToast('兑换成功！')
  } catch {}
}

onMounted(() => {
  loadItems()
})
</script>

<style scoped>
.coin-bar { padding: 12px 16px; background: #fff7e6; text-align: center; font-size: 14px; }
.coin-bar strong { color: #fa8c16; font-size: 18px; }
.shop-item { text-align: center; padding: 12px; background: #fff; border-radius: 8px; width: 100%; }
.item-icon { font-size: 36px; margin: 8px 0; }
.shop-item h4 { margin: 4px 0; font-size: 14px; }
.shop-item p { color: #999; font-size: 12px; margin: 4px 0; }
.item-bottom { display: flex; justify-content: space-between; align-items: center; margin-top: 8px; }
.price { color: #fa8c16; font-weight: bold; }
</style>
