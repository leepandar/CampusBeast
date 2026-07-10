<template>
  <div class="groups-page">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>小组管理</span>
          <el-button type="primary" @click="showCreateDialog = true">新建小组</el-button>
        </div>
      </template>
      <el-row :gutter="16">
        <el-col :span="8" v-for="group in groups" :key="group.id">
          <el-card shadow="hover" class="group-card">
            <h3>{{ group.name }}</h3>
            <p class="group-desc">{{ group.description || '暂无描述' }}</p>
            <div class="group-members">
              <el-tag v-for="m in group.members" :key="m.id" size="small" closable @close="removeMember(group.id, m.id)">
                {{ m.studentName }}
              </el-tag>
              <el-button size="small" @click="addMember(group.id)">+ 添加</el-button>
            </div>
            <div class="group-actions">
              <el-button size="small" type="success" @click="groupScore(group.id)">小组加分</el-button>
              <el-button size="small" type="danger" @click="deleteGroup(group.id)">删除</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <el-dialog v-model="showCreateDialog" title="新建小组" width="400px">
      <el-form :model="form">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="createGroup">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { groupApi, scoreApi } from '../../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const groups = ref<any[]>([])
const showCreateDialog = ref(false)
const form = reactive({ name: '', description: '' })

async function loadGroups() {
  try {
    const res: any = await groupApi.list(1)
    groups.value = res.data || []
  } catch {}
}

async function createGroup() {
  try {
    await groupApi.create({ ...form, classId: 1 })
    ElMessage.success('小组已创建')
    showCreateDialog.value = false
    loadGroups()
  } catch {}
}

async function deleteGroup(id: number) {
  await ElMessageBox.confirm('确定删除该小组？')
  try {
    await groupApi.delete(id)
    ElMessage.success('已删除')
    loadGroups()
  } catch {}
}

function addMember(groupId: number) { ElMessage.info('添加成员功能待完善') }
async function removeMember(groupId: number, memberId: number) {
  try {
    await groupApi.removeMember(groupId, memberId)
    ElMessage.success('已移除')
    loadGroups()
  } catch {}
}

function groupScore(groupId: number) { ElMessage.info('小组加分功能待完善') }

onMounted(loadGroups)
</script>

<style scoped>
.group-card { margin-bottom: 16px; }
.group-desc { color: #999; font-size: 13px; margin: 8px 0; }
.group-members { display: flex; flex-wrap: wrap; gap: 6px; margin: 12px 0; }
.group-actions { display: flex; gap: 8px; margin-top: 12px; }
</style>
