<template>
  <div class="bind-page">
    <van-nav-bar title="绑定孩子" />
    <div class="bind-content">
      <p>请输入老师提供的绑定码</p>
      <van-field v-model="bindCode" label="绑定码" placeholder="请输入6位绑定码" maxlength="6" />
      <van-button type="primary" block style="margin-top: 24px" @click="handleBind" :loading="loading">
        确认绑定
      </van-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { parentApi } from '../../../api'
import { showToast } from 'vant'

const router = useRouter()
const bindCode = ref('')
const loading = ref(false)

async function handleBind() {
  if (!bindCode.value) { showToast('请输入绑定码'); return }
  loading.value = true
  try {
    await parentApi.bind(bindCode.value)
    showToast('绑定成功！')
    router.push('/parent/children')
  } catch {} finally {
    loading.value = false
  }
}
</script>

<style scoped>
.bind-content { padding: 24px 16px; }
.bind-content p { text-align: center; margin-bottom: 24px; color: #666; }
</style>
