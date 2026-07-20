<template>
  <div class="home-page">
    <div class="home-card" v-if="userStore.userInfo">
      <h1>欢迎回来，{{ userStore.userInfo.nickname }}！</h1>
      <p>正在跳转到您的工作台...</p>
    </div>
    <div class="home-card" v-else>
      <h1>🏫 班宠乐园</h1>
      <p>请登录以继续</p>
      <router-link to="/login">
        <el-button type="primary" size="large">去登录</el-button>
      </router-link>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()

onMounted(async () => {
  if (!userStore.isLoggedIn()) {
    router.push('/login')
    return
  }
  if (!userStore.userInfo) {
    await userStore.fetchUserInfo()
  }
  // 根据角色跳转
  if (userStore.isTeacher()) router.push('/teacher')
  else if (userStore.isStudent()) router.push('/student')
  else if (userStore.isParent()) router.push('/parent')
  else router.push('/login')
})
</script>

<style scoped>
.home-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: #f0f2f5; }
.home-card { text-align: center; background: #fff; padding: 60px; border-radius: 12px; box-shadow: 0 4px 20px rgba(0,0,0,0.1); }
.home-card h1 { margin-bottom: 16px; }
.home-card p { color: #999; margin-bottom: 24px; }
</style>
