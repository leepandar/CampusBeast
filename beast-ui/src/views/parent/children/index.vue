<template>
  <div class="children-page">
    <van-nav-bar title="我的孩子" />
    <van-empty v-if="children.length === 0" description="还没有绑定孩子">
      <van-button type="primary" size="small" @click="router.push('/parent/bind')">去绑定</van-button>
    </van-empty>
    <van-cell-group v-for="child in children" :key="child.id" inset style="margin-top: 8px">
      <van-cell :title="child.name" :label="child.className" is-link @click="router.push(`/parent/children/${child.id}`)" icon="friends-o" />
    </van-cell-group>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { parentApi } from '../../../api'

const router = useRouter()
const children = ref<any[]>([])

onMounted(async () => {
  try {
    const res: any = await parentApi.children()
    children.value = res.data || []
  } catch {}
})
</script>
