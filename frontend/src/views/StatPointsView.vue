<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { statApi, employeeApi } from '@/api/modules'
import * as echarts from 'echarts'
import ModalDialog from '@/components/ModalDialog.vue'

const data = ref<any>(null)
const chartRanking = ref<HTMLElement | null>(null)
const showModal = ref(false)
const currentEmpName = ref('')
const currentLogs = ref<any[]>([])
const allEmployees = ref<any[]>([])

onMounted(async () => {
  data.value = await statApi.points()
  // Mock 一些列表数据
  const empRes = await employeeApi.page({ page: 1, size: 50 })
  allEmployees.value = empRes.records.map((r: any) => ({
    ...r,
    points: 1000 + Math.floor(Math.random() * 500) - 100, // mock points
    added: Math.floor(Math.random() * 100),
    deducted: Math.floor(Math.random() * 50)
  })).sort((a, b) => b.points - a.points)
  
  renderRanking()
})

function renderRanking() {
  if (!chartRanking.value || !data.value) return
  const myChart = echarts.init(chartRanking.value)
  const rankingData = data.value.ranking || []
  
  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value', name: '总积分' },
    yAxis: { 
      type: 'category', 
      data: rankingData.map((d: any) => d.name).reverse(),
      axisLabel: { interval: 0 }
    },
    series: [
      {
        name: '积分',
        type: 'bar',
        itemStyle: { color: '#8b5cf6', borderRadius: [0, 4, 4, 0] },
        label: { show: true, position: 'right', color: '#111827' },
        data: rankingData.map((d: any) => d.points).reverse()
      }
    ]
  }
  myChart.setOption(option)
  window.addEventListener('resize', () => myChart.resize())
}

function viewLogs(emp: any) {
  currentEmpName.value = emp.name
  // Mock 流水
  currentLogs.value = [
    { time: '2026-05-15 10:00:00', reason: '项目上线突出贡献', change: '+50' },
    { time: '2026-04-20 09:30:00', reason: '迟到', change: '-10' },
    { time: '2026-03-01 14:00:00', reason: '年度优秀员工奖', change: '+200' }
  ]
  showModal.value = true
}
</script>

<template>
  <div class="page-stack">
    <div class="split-page" style="grid-template-columns: 1fr 2fr;">
      <section class="panel">
        <header class="panel-heading">
          <h2>部门积分 TOP 5 风云榜</h2>
        </header>
        <div ref="chartRanking" style="width: 100%; height: 350px;"></div>
      </section>

      <section class="panel">
        <header class="panel-heading">
          <div>
            <span>Points Management</span>
            <h2>员工积分明细表</h2>
          </div>
        </header>
        <table class="data-table">
          <thead>
            <tr>
              <th>姓名</th>
              <th>部门</th>
              <th>总加分</th>
              <th>总减分</th>
              <th>最终可用积分</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="emp in allEmployees" :key="emp.employeeId">
              <td><strong>{{ emp.name }}</strong></td>
              <td>{{ emp.deptName }}</td>
              <td style="color: #10b981;">+{{ emp.added }}</td>
              <td style="color: #ef4444;">-{{ emp.deducted }}</td>
              <td><strong>{{ emp.points }}</strong></td>
              <td class="table-actions">
                <button @click="viewLogs(emp)">查看流水账</button>
              </td>
            </tr>
          </tbody>
        </table>
      </section>
    </div>

    <!-- 流水账 Modal -->
    <ModalDialog v-model="showModal" :title="`${currentEmpName} 的积分变动流水`" width="550px">
      <table class="data-table">
        <thead>
          <tr><th>时间</th><th>变动事由</th><th>积分变更</th></tr>
        </thead>
        <tbody>
          <tr v-for="(log, idx) in currentLogs" :key="idx">
            <td style="color: #6b7280; font-size: 0.9rem;">{{ log.time }}</td>
            <td>{{ log.reason }}</td>
            <td>
              <span :style="{ color: log.change.startsWith('+') ? '#10b981' : '#ef4444', fontWeight: 'bold' }">
                {{ log.change }}
              </span>
            </td>
          </tr>
        </tbody>
      </table>
      <template #footer>
        <button class="ghost-button" @click="showModal = false">关闭</button>
      </template>
    </ModalDialog>
  </div>
</template>
