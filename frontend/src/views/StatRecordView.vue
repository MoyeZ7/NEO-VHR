<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { statApi } from '@/api/modules'
import * as echarts from 'echarts'

const data = ref<any>(null)
const chartTrend = ref<HTMLElement | null>(null)
const chartRadar = ref<HTMLElement | null>(null)

// 模拟导出数据
const mockRecords = [
  { time: '2026-05-18 10:00', type: '入职', emp: '新员工A', dept: '研发中心' },
  { time: '2026-05-15 14:30', type: '调岗', emp: '平台工程师', dept: '平台架构组' },
  { time: '2026-05-12 09:00', type: '调薪', emp: 'HR 专员', dept: '人力资源部' },
  { time: '2026-05-01 18:00', type: '离职', emp: '前员工B', dept: '销售部' },
]

onMounted(async () => {
  data.value = await statApi.records()
  renderTrend()
  renderRadar()
})

function renderTrend() {
  if (!chartTrend.value || !data.value) return
  const myChart = echarts.init(chartTrend.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['入职', '离职', '调岗', '调薪'] },
    xAxis: { type: 'category', boundaryGap: false, data: data.value.trend.months },
    yAxis: { type: 'value' },
    series: [
      { name: '入职', type: 'line', data: data.value.trend.hires, smooth: true },
      { name: '离职', type: 'line', data: data.value.trend.leaves, smooth: true },
      { name: '调岗', type: 'line', data: data.value.trend.transfers, smooth: true },
      { name: '调薪', type: 'line', data: data.value.trend.salaryAdjusts, smooth: true }
    ]
  }
  myChart.setOption(option)
  window.addEventListener('resize', () => myChart.resize())
}

function renderRadar() {
  if (!chartRadar.value || !data.value) return
  const myChart = echarts.init(chartRadar.value)
  const option = {
    tooltip: {},
    radar: {
      indicator: data.value.radar.indicators
    },
    series: [{
      name: '各部门活跃度',
      type: 'radar',
      data: [
        {
          value: data.value.radar.values,
          name: '异动频率',
          areaStyle: { color: 'rgba(59, 130, 246, 0.2)' }
        }
      ]
    }]
  }
  myChart.setOption(option)
  window.addEventListener('resize', () => myChart.resize())
}

function exportExcel() {
  alert('功能正在接入财务系统审计模块，敬请期待')
}
</script>

<template>
  <div class="page-stack">
    <div class="split-page" style="grid-template-columns: 2fr 1fr;">
      <section class="panel">
        <header class="panel-heading"><h2>各类人事异动趋势</h2></header>
        <div ref="chartTrend" style="height: 350px;"></div>
      </section>

      <section class="panel">
        <header class="panel-heading"><h2>各部门异动活跃度 (雷达图)</h2></header>
        <div ref="chartRadar" style="height: 350px;"></div>
      </section>
    </div>

    <section class="panel mt-4">
      <header class="panel-heading">
        <h2>异动数据汇总审计表</h2>
        <div class="toolbar">
          <button class="ghost-button" @click="exportExcel">全量导出审计 Excel</button>
        </div>
      </header>
      <table class="data-table">
        <thead>
          <tr>
            <th>异动时间</th>
            <th>类型</th>
            <th>涉及员工</th>
            <th>关联部门</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(rec, i) in mockRecords" :key="i">
            <td>{{ rec.time }}</td>
            <td>
              <span class="type-badge" :class="{'t-in': rec.type==='入职', 't-out': rec.type==='离职', 't-move': rec.type==='调岗', 't-pay': rec.type==='调薪'}">
                {{ rec.type }}
              </span>
            </td>
            <td><strong>{{ rec.emp }}</strong></td>
            <td>{{ rec.dept }}</td>
          </tr>
        </tbody>
      </table>
    </section>
  </div>
</template>

<style scoped>
.mt-4 { margin-top: 24px; }
.type-badge { padding: 4px 8px; border-radius: 4px; font-size: 0.8rem; font-weight: 500; }
.t-in { background: #dcfce7; color: #059669; }
.t-out { background: #fee2e2; color: #dc2626; }
.t-move { background: #e0e7ff; color: #4338ca; }
.t-pay { background: #fef3c7; color: #d97706; }
</style>
