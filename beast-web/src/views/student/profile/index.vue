<template>
  <div class="profile-page">
    <van-nav-bar title="我的" />
    <div class="profile-header">
      <van-image round width="72" height="72">
        <template #error><div class="avatar-placeholder">{{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}</div></template>
      </van-image>
      <h3>{{ userStore.userInfo?.nickname }}</h3>
    </div>
    <van-cell-group inset>
      <van-cell title="我的积分" :value="String(myScore)" icon="star-o" />
      <van-cell title="我的班币" :value="String(myCoin)" icon="gold-coin-o" />
      <van-cell title="我的神兽" :label="beast?.name || '暂无'" icon="pet" />
    </van-cell-group>
    <van-cell-group inset style="margin-top: 16px">
      <van-cell title="退出登录" is-link @click="handleLogout" icon="revoke" />
    </van-cell-group>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../../stores/user'
import { beastApi } from '../../../api'

const router = useRouter()
const userStore = useUserStore()
const myScore = ref(0)
const myCoin = ref(0)
const beast = ref<any>(null)

function handleLogout() {
  userStore.logout()
  router.push('/login')
}

onMounted(async () => {
  const studentId = userStore.userInfo?.id || 0
  try {
    const res: any = await beastApi.my(studentId)
    beast.value = res.data
    myScore.value = res.data?.score || 0
    myCoin.value = res.data?.coin || 0
  } catch {}
})
</script>

<style scoped>
.profile-header { text-align: center; padding: 24px 0; background: #f7f8fa; }
.avatar-placeholder { width: 72px; height: 72px; border-radius: 50%; background: #409eff; color: #fff; display: flex; align-items: center; justify-content: center; font-size: 28px; }
</style>
