<template>
  <div class="report-page">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>成长报表</span>
          <div>
            <el-select v-model="selectedStudent" placeholder="选择学生" style="width: 200px; margin-right: 12px" clearable>
              <el-option v-for="s in students" :key="s.id" :label="s.name" :value="s.id" />
            </el-select>
            <el-button type="success" @click="exportReport">导出 Excel</el-button>
          </div>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :span="16">
          <h4>积分趋势（近 30 天）</h4>
          <div ref="chartRef" style="height: 350px"></div>
        </el-col>
        <el-col :span="8">
          <h4>班级总览</h4>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="学生总数">{{ overview.studentCount || 0 }}</el-descriptions-item>
            <el-descriptions-item label="总积分">{{ overview.totalScore || 0 }}</el-descriptions-item>
            <el-descriptions-item label="平均积分">{{ overview.avgScore || 0 }}</el-descriptions-item>
            <el-descriptions-item label="最高分">{{ overview.topScore || 0 }}</el-descriptions-item>
          </el-descriptions>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { studentApi, reportApi } from '../../../api'
import * as echarts from 'echarts'

const students = ref<any[]>([])
const selectedStudent = ref<number | null>(null)
const overview = ref<any>({})
const chartRef = ref<HTMLElement>()
let chart: echarts.ECharts | null = null

async function loadData() {
  try {
    const res: any = await studentApi.list(1)
    students.value = res.data || []
    const ovRes: any = await reportApi.classOverview(1)
    overview.value = ovRes.data || {}
  } catch {}
}

async function loadTrend() {
  if (!selectedStudent.value || !chartRef.value) return
  if (!chart) chart = echarts.init(chartRef.value)
  try {
    const res: any = await reportApi.trend(selectedStudent.value, 30)
    const data = res.data || []
    chart.setOption({
      xAxis: { type: 'category', data: data.map((d: any) => d.date) },
      yAxis: { type: 'value' },
      series: [{ data: data.map((d: any) => d.score), type: 'line', smooth: true, areaStyle: {} }],
      tooltip: { trigger: 'axis' },
    })
  } catch {}
}

function exportReport() {
  reportApi.export(1).then((res: any) => {
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = '成长报表.xlsx'
    a.click()
    URL.revokeObjectURL(url)
  })
}

watch(selectedStudent, loadTrend)
onMounted(loadData)
</script>
