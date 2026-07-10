<template>
  <div class="rules-page">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>积分规则管理</span>
          <el-button type="primary" @click="showCreateDialog = true">新建规则</el-button>
        </div>
      </template>
      <el-table :data="rules" stripe>
        <el-table-column prop="name" label="规则名称" />
        <el-table-column prop="value" label="分值">
          <template #default="{ row }">
            <el-tag :type="row.value > 0 ? 'success' : 'danger'">{{ row.value > 0 ? '+' : '' }}{{ row.value }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="说明" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" @click="editRule(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteRule(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showCreateDialog" :title="editingRule ? '编辑规则' : '新建规则'" width="450px">
      <el-form :model="form">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="分值"><el-input-number v-model="form.value" :min="-10" :max="10" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="form.description" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="saveRule">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { scoreApi } from '../../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const rules = ref<any[]>([])
const showCreateDialog = ref(false)
const editingRule = ref<any>(null)
const form = reactive({ name: '', value: 1, description: '' })

async function loadRules() {
  try {
    const res: any = await scoreApi.rules(1)
    rules.value = res.data || []
  } catch {}
}

function editRule(row: any) {
  editingRule.value = row
  Object.assign(form, row)
  showCreateDialog.value = true
}

async function saveRule() {
  try {
    if (editingRule.value) {
      await scoreApi.updateRule(editingRule.value.id, { ...form, classId: 1 })
    } else {
      await scoreApi.createRule({ ...form, classId: 1 })
    }
    ElMessage.success('保存成功')
    showCreateDialog.value = false
    editingRule.value = null
    loadRules()
  } catch {}
}

async function deleteRule(id: number) {
  await ElMessageBox.confirm('确定删除该规则？')
  try {
    await scoreApi.deleteRule(id)
    ElMessage.success('已删除')
    loadRules()
  } catch {}
}

onMounted(loadRules)
</script>
