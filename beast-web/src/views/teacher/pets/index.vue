<template>
  <div class="pets-page">
    <el-card>
      <template #header><span>宠物图鉴</span></template>
      <el-row :gutter="16">
        <el-col :span="6" v-for="pet in collection" :key="pet.evolutionId">
          <el-card shadow="hover" :class="{ 'locked': !pet.unlocked }">
            <div class="pet-icon">{{ pet.unlocked ? pet.icon : '🔒' }}</div>
            <h4>{{ pet.name }}</h4>
            <p>{{ pet.description }}</p>
            <el-tag :type="pet.unlocked ? 'success' : 'info'" size="small">
              {{ pet.unlocked ? '已解锁' : '未解锁' }}
            </el-tag>
          </el-card>
        </el-col>
      </el-row>
      <el-empty v-if="collection.length === 0" description="暂无宠物图鉴数据" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { beastApi } from '../../../api'

const collection = ref<any[]>([])

onMounted(async () => {
  try {
    const res: any = await beastApi.collection(1)
    collection.value = res.data || []
  } catch {}
})
</script>

<style scoped>
.pet-icon { font-size: 48px; text-align: center; margin: 12px 0; }
.locked { opacity: 0.5; }
</style>
