<template>
  <div class="students-page">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>学生管理</span>
          <div>
            <el-button type="primary" @click="showAddDialog = true">添加学生</el-button>
            <el-button @click="refreshBindCode">刷新绑定码</el-button>
          </div>
        </div>
      </template>
      <el-table :data="students" stripe>
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="studentNo" label="学号" />
        <el-table-column prop="score" label="积分" />
        <el-table-column prop="coin" label="班币" />
        <el-table-column prop="bindCode" label="家长绑定码">
          <template #default="{ row }">
            <el-tag v-if="row.bindCode">{{ row.bindCode }}</el-tag>
            <el-button v-else size="small" @click="generateCode(row)">生成</el-button>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="editStudent(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteStudent(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showAddDialog" title="添加学生" width="400px">
      <el-form :model="form">
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="学号"><el-input v-model="form.studentNo" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="addStudent">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { studentApi } from '../../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const students = ref<any[]>([])
const showAddDialog = ref(false)
const form = reactive({ name: '', studentNo: '' })

async function loadStudents() {
  try {
    const res: any = await studentApi.list(1)
    students.value = res.data || []
  } catch {}
}

async function addStudent() {
  ElMessage.info('添加学生功能待后端接口完善')
  showAddDialog.value = false
}

function editStudent(row: any) {
  ElMessage.info('编辑功能待完善')
}

async function deleteStudent(row: any) {
  await ElMessageBox.confirm(`确定删除学生 ${row.name}？`)
  ElMessage.info('删除功能待后端接口完善')
}

async function generateCode(row: any) {
  try {
    const res: any = await studentApi.bindCode(row.id)
    row.bindCode = res.data
    ElMessage.success('绑定码已生成')
  } catch {}
}

function refreshBindCode() { ElMessage.info('批量刷新绑定码') }

onMounted(loadStudents)
</script>
