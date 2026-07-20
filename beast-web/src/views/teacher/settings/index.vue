<template>
  <div class="settings-page">
    <el-card>
      <template #header><span>系统设置</span></template>
      <el-form :model="form" label-width="120px">
        <el-divider>个人信息</el-divider>
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="头像"><el-input v-model="form.avatar" placeholder="头像 URL" /></el-form-item>
        <el-divider>修改密码</el-divider>
        <el-form-item label="旧密码"><el-input v-model="form.oldPassword" type="password" /></el-form-item>
        <el-form-item label="新密码"><el-input v-model="form.newPassword" type="password" /></el-form-item>
        <el-form-item>
          <el-button type="primary" @click="saveSettings">保存设置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, onMounted } from 'vue'
import { useUserStore } from '../../../stores/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const form = reactive({ nickname: '', phone: '', avatar: '', oldPassword: '', newPassword: '' })

onMounted(() => {
  if (userStore.userInfo) {
    form.nickname = userStore.userInfo.nickname
    form.phone = userStore.userInfo.phone
    form.avatar = userStore.userInfo.avatar
  }
})

function saveSettings() {
  ElMessage.success('设置已保存（待后端接口完善）')
}
</script>
