<template>
  <div class="lottery-page">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>抽奖系统管理</span>
          <el-button type="primary" @click="showCreateDialog = true">新建抽奖</el-button>
        </div>
      </template>
      <el-table :data="configs" stripe>
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="cost" label="消耗班币" />
        <el-table-column prop="enabled" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="editConfig(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteConfig(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showCreateDialog" :title="editingConfig ? '编辑' : '新建'" width="500px">
      <el-form :model="form">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="消耗班币"><el-input-number v-model="form.cost" :min="0" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="form.enabled" /></el-form-item>
        <el-divider>奖品配置（JSON）</el-divider>
        <el-form-item label="奖品列表">
          <div v-for="(prize, i) in form.prizes" :key="i" style="display: flex; gap: 8px; margin-bottom: 8px">
            <el-input v-model="prize.name" placeholder="奖品名称" />
            <el-input-number v-model="prize.probability" :min="0" :max="1" :step="0.1" placeholder="概率" />
            <el-button type="danger" @click="form.prizes.splice(i, 1)">删除</el-button>
          </div>
          <el-button @click="form.prizes.push({ name: '', probability: 0.1 })">+ 添加奖品</el-button>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="saveConfig">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { lotteryApi } from '../../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const configs = ref<any[]>([])
const showCreateDialog = ref(false)
const editingConfig = ref<any>(null)
const form = reactive({ name: '', cost: 10, enabled: true, prizes: [{ name: '', probability: 0.1 }] as any[] })

async function loadConfigs() {
  try {
    const res: any = await lotteryApi.configs(1)
    configs.value = res.data || []
  } catch {}
}

function editConfig(row: any) {
  editingConfig.value = row
  Object.assign(form, row)
  showCreateDialog.value = true
}

async function saveConfig() {
  try {
    if (editingConfig.value) {
      await lotteryApi.updateConfig(editingConfig.value.id, { ...form, classId: 1 })
    } else {
      await lotteryApi.createConfig({ ...form, classId: 1 })
    }
    ElMessage.success('保存成功')
    showCreateDialog.value = false
    editingConfig.value = null
    loadConfigs()
  } catch {}
}

async function deleteConfig(id: number) {
  await ElMessageBox.confirm('确定删除？')
  try {
    await lotteryApi.deleteConfig(id)
    ElMessage.success('已删除')
    loadConfigs()
  } catch {}
}

onMounted(loadConfigs)
</script>
