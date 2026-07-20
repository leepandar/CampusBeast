<template>
  <div class="scoring-page">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>课堂积分</span>
          <el-select v-model="selectedClassId" placeholder="选择班级" style="width: 200px">
            <el-option v-for="c in classes" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </div>
      </template>

      <!-- 积分规则快选 -->
      <div class="rule-tags">
        <el-button v-for="rule in rules" :key="rule.id" :type="rule.value > 0 ? 'success' : 'danger'" @click="selectRule(rule)">
          {{ rule.name }} ({{ rule.value > 0 ? '+' : '' }}{{ rule.value }})
        </el-button>
        <el-button @click="showCustomDialog = true">自定义加分</el-button>
      </div>

      <!-- 学生列表 -->
      <el-table :data="students" stripe @selection-change="handleSelectionChange" class="student-table">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="name" label="学生" />
        <el-table-column prop="score" label="积分" width="100" />
        <el-table-column prop="coin" label="班币" width="100" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="quickScore(row, 1)">+1</el-button>
            <el-button size="small" type="success" @click="quickScore(row, 2)">+2</el-button>
            <el-button size="small" type="danger" @click="quickScore(row, -1)">-1</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 批量操作 -->
      <div class="batch-actions" v-if="selectedStudents.length > 0">
        <span>已选 {{ selectedStudents.length }} 人</span>
        <el-button type="success" @click="batchScore(1)">批量 +1</el-button>
        <el-button type="success" @click="batchScore(2)">批量 +2</el-button>
        <el-button type="danger" @click="batchScore(-1)">批量 -1</el-button>
      </div>
    </el-card>

    <!-- 自定义加分弹窗 -->
    <el-dialog v-model="showCustomDialog" title="自定义加分" width="400px">
      <el-form :model="customForm">
        <el-form-item label="原因">
          <el-input v-model="customForm.reason" placeholder="如：回答问题" />
        </el-form-item>
        <el-form-item label="分值">
          <el-input-number v-model="customForm.value" :min="-10" :max="10" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCustomDialog = false">取消</el-button>
        <el-button type="primary" @click="applyCustomScore">应用到选中学生</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { scoreApi, classApi, studentApi } from '../../../api'
import { ElMessage } from 'element-plus'

const selectedClassId = ref(1)
const classes = ref<any[]>([{ id: 1, name: '默认班级' }])
const students = ref<any[]>([])
const rules = ref<any[]>([])
const selectedStudents = ref<any[]>([])
const showCustomDialog = ref(false)
const customForm = reactive({ reason: '', value: 1 })
const selectedRule = ref<any>(null)

function handleSelectionChange(rows: any[]) { selectedStudents.value = rows }
function selectRule(rule: any) { selectedRule.value = rule }

async function quickScore(student: any, value: number) {
  try {
    await scoreApi.add({ studentId: student.id, value, reason: selectedRule.value?.name || '课堂表现' })
    student.score = (student.score || 0) + value
    ElMessage.success(`${student.name} ${value > 0 ? '+' : ''}${value} 分`)
  } catch {}
}

async function batchScore(value: number) {
  const ids = selectedStudents.value.map(s => s.id)
  try {
    await scoreApi.batchAdd({ studentIds: ids, value, reason: selectedRule.value?.name || '课堂表现' })
    selectedStudents.value.forEach(s => s.score = (s.score || 0) + value)
    ElMessage.success(`已为 ${ids.length} 名学生 ${value > 0 ? '+' : ''}${value} 分`)
  } catch {}
}

async function applyCustomScore() {
  if (selectedStudents.value.length === 0) {
    ElMessage.warning('请先选择学生')
    return
  }
  const ids = selectedStudents.value.map(s => s.id)
  await scoreApi.batchAdd({ studentIds: ids, value: customForm.value, reason: customForm.reason || '自定义' })
  showCustomDialog.value = false
  ElMessage.success('已应用')
}

onMounted(async () => {
  try {
    const res: any = await classApi.list()
    if (res.data) classes.value = res.data
    const ruleRes: any = await scoreApi.rules(selectedClassId.value)
    if (ruleRes.data) rules.value = ruleRes.data
    const stuRes: any = await studentApi.list(selectedClassId.value)
    if (stuRes.data) students.value = stuRes.data
  } catch {}
})
</script>

<style scoped>
.rule-tags { margin-bottom: 20px; display: flex; flex-wrap: wrap; gap: 8px; }
.student-table { margin-top: 16px; }
.batch-actions { margin-top: 16px; display: flex; align-items: center; gap: 12px; padding: 12px; background: #f5f5f5; border-radius: 8px; }
</style>
