<template>
  <div class="mobile-layout">
    <div class="mobile-content">
      <router-view />
    </div>
    <van-tabbar v-model="activeTab" route>
      <van-tabbar-item v-for="tab in tabs" :key="tab.path" :to="tab.path" :icon="tab.icon">
        {{ tab.label }}
      </van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'

const route = useRoute()
const userStore = useUserStore()
const activeTab = ref(0)

const studentTabs = [
  { path: '/student/home', label: '首页', icon: 'home-o' },
  { path: '/student/tasks', label: '任务', icon: 'todo-list-o' },
  { path: '/student/shop', label: '小卖部', icon: 'shopping-cart-o' },
  { path: '/student/lottery', label: '抽奖', icon: 'gift-o' },
  { path: '/student/profile', label: '我的', icon: 'user-o' },
]

const parentTabs = [
  { path: '/parent/children', label: '孩子', icon: 'friends-o' },
  { path: '/parent/bind', label: '绑定', icon: 'link-o' },
]

const tabs = computed(() => userStore.isParent() ? parentTabs : studentTabs)
</script>

<style scoped>
.mobile-layout { max-width: 480px; margin: 0 auto; min-height: 100vh; background: #f7f8fa; padding-bottom: 50px; }
.mobile-content { min-height: calc(100vh - 50px); }
</style>
