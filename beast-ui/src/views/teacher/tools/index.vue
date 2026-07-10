<template>
  <div class="tools-page">
    <h2>课堂工具箱</h2>
    <p style="color: #999; margin-bottom: 24px">点击工具卡片在大屏中打开对应工具</p>
    <el-row :gutter="20">
      <el-col :span="6" v-for="tool in tools" :key="tool.name">
        <el-card shadow="hover" class="tool-card" @click="openTool(tool.path)">
          <div class="tool-icon">{{ tool.icon }}</div>
          <h3>{{ tool.name }}</h3>
          <p>{{ tool.desc }}</p>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
const tools = [
  { name: '积分排行榜', icon: '🏆', desc: '实时积分排名大屏展示', path: '/screen/scoreboard/1' },
  { name: '随机点名', icon: '🎯', desc: '随机抽取学生回答问题', path: '/screen/rollcall/1' },
  { name: '计时器', icon: '⏱️', desc: '课堂计时/倒计时工具', path: '/screen/timer' },
  { name: '大转盘', icon: '🎡', desc: '随机抽取学生或任务', path: '/screen/wheel/1' },
  { name: '砸金蛋', icon: '🥚', desc: '趣味抽奖互动', path: '/screen/egg/1' },
  { name: '刮刮卡', icon: '🎫', desc: '刮开查看奖励', path: '/screen/scratch/1' },
  { name: '考试时钟', icon: '🕐', desc: '考试倒计时显示', path: '/screen/exam-clock' },
]

function openTool(path: string) {
  window.open(path, '_blank')
}
</script>

<style scoped>
.tool-card { cursor: pointer; text-align: center; transition: transform 0.2s; margin-bottom: 20px; }
.tool-card:hover { transform: translateY(-4px); }
.tool-icon { font-size: 48px; margin: 16px 0; }
.tool-card h3 { margin: 8px 0 4px; }
.tool-card p { color: #999; font-size: 13px; }
</style>
