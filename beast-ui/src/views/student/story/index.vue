<template>
  <div class="story-page">
    <van-nav-bar title="每日故事" />
    <div class="story-content" v-if="story">
      <h2>{{ story.title }}</h2>
      <div class="story-text">{{ story.content }}</div>
      <div class="story-actions">
        <van-button type="primary" @click="interact('LIKE')">👍 喜欢</van-button>
        <van-button @click="interact('SHARE')">📤 分享</van-button>
      </div>
    </div>
    <van-empty v-else description="今日暂无故事" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { showToast } from 'vant'

const story = ref<any>(null)

function interact(type: string) {
  showToast(type === 'LIKE' ? '已点赞！' : '已分享！')
}
</script>

<style scoped>
.story-content { padding: 16px; }
.story-content h2 { margin-bottom: 16px; }
.story-text { line-height: 1.8; color: #333; font-size: 15px; }
.story-actions { display: flex; gap: 12px; margin-top: 24px; justify-content: center; }
</style>
