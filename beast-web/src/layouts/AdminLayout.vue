<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="aside">
      <div class="logo">
        <h2>🏫 班宠乐园</h2>
      </div>
      <el-menu :default-active="activeMenu" router class="aside-menu">
        <el-menu-item index="/teacher/dashboard">
          <el-icon><HomeFilled /></el-icon><span>工作台</span>
        </el-menu-item>
        <el-menu-item index="/teacher/scoring">
          <el-icon><Star /></el-icon><span>课堂积分</span>
        </el-menu-item>
        <el-menu-item index="/teacher/students">
          <el-icon><User /></el-icon><span>学生管理</span>
        </el-menu-item>
        <el-menu-item index="/teacher/groups">
          <el-icon><UserFilled /></el-icon><span>小组管理</span>
        </el-menu-item>
        <el-menu-item index="/teacher/rules">
          <el-icon><Setting /></el-icon><span>积分规则</span>
        </el-menu-item>
        <el-menu-item index="/teacher/shop">
          <el-icon><ShoppingCart /></el-icon><span>小卖部</span>
        </el-menu-item>
        <el-menu-item index="/teacher/lottery">
          <el-icon><Present /></el-icon><span>抽奖系统</span>
        </el-menu-item>
        <el-menu-item index="/teacher/tools">
          <el-icon><Tools /></el-icon><span>课堂工具箱</span>
        </el-menu-item>
        <el-menu-item index="/teacher/report">
          <el-icon><DataLine /></el-icon><span>成长报表</span>
        </el-menu-item>
        <el-menu-item index="/teacher/pets">
          <el-icon><Aim /></el-icon><span>宠物管理</span>
        </el-menu-item>
        <el-menu-item index="/teacher/settings">
          <el-icon><MoreFilled /></el-icon><span>系统设置</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/teacher' }">首页</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="user-info">
              <el-avatar :size="32">{{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}</el-avatar>
              <span class="username">{{ userStore.userInfo?.nickname || '用户' }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/teacher/settings')">个人设置</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import {
  HomeFilled, Star, User, UserFilled, Setting, ShoppingCart,
  Present, Tools, DataLine, Aim, MoreFilled
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const activeMenu = computed(() => route.path)

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.admin-layout { height: 100vh; }
.aside { background: #304156; overflow-y: auto; }
.logo { padding: 20px; text-align: center; }
.logo h2 { color: #fff; font-size: 18px; margin: 0; }
.aside-menu { border-right: none; background: #304156; }
.aside-menu .el-menu-item { color: #bfcbd9; }
.aside-menu .el-menu-item:hover, .aside-menu .el-menu-item.is-active { background: #263445; color: #409eff; }
.header { display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #eee; padding: 0 20px; }
.header-right { display: flex; align-items: center; }
.user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.username { font-size: 14px; }
.main { background: #f0f2f5; padding: 20px; }
</style>
