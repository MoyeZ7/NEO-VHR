<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { statApi } from '@/api/modules'
import * as echarts from 'echarts'

const data = ref<any>(null)
const chartTrend = ref<HTMLElement | null>(null)
const chartStructure = ref<HTMLElement | null>(null)

onMounted(async () => {
  data.value = await statApi.general()
  renderTrend()
  renderStructure()
})

function renderTrend() {
  if (!chartTrend.value || !data.value) return
  const myChart = echarts.init(chartTrend.value)
  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'cross' } },
    legend: { data: ['入职', '离职', '总人数'] },
    xAxis: [
      { type: 'category', data: data.value.trend.months, axisPointer: { type: 'shadow' } }
    ],
    yAxis: [
      { type: 'value', name: '变动人数', min: 0, interval: 5 },
      { type: 'value', name: '总人数', min: 0, interval: 20 }
    ],
    series: [
      {
        name: '入职',
        type: 'bar',
        itemStyle: { color: '#ef4444' },
        data: data.value.trend.hires
      },
      {
        name: '离职',
        type: 'bar',
        itemStyle: { color: '#10b981' },
        data: data.value.trend.lefts
      },
      {
        name: '总人数',
        type: 'line',
        yAxisIndex: 1,
        itemStyle: { color: '#3b82f6' },
        data: data.value.trend.totals
      }
    ]
  }
  myChart.setOption(option)
  window.addEventListener('resize', () => myChart.resize())
}

function renderStructure() {
  if (!chartStructure.value || !data.value) return
  const myChart = echarts.init(chartStructure.value)
  const option = {
    tooltip: { trigger: 'item', formatter: '{a} <br/>{b}: ¥{c} ({d}%)' },
    legend: { orient: 'vertical', left: 'left' },
    series: [
      {
        name: '薪资结构',
        type: 'pie',
        radius: '50%',
        data: data.value.salaryStructure,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }
  myChart.setOption(option)
  window.addEventListener('resize', () => myChart.resize())
}
</script>

<template>
  <div class="page-stack">
    <div class="metric-grid" v-if="data">
      <div class="metric-card">
        <p>当前在职总人数</p>
        <strong style="color: #3b82f6">{{ data.cards.totalActive }}</strong>
      </div>
      <div class="metric-card">
        <p>本月新入职</p>
        <strong style="color: #10b981">+{{ data.cards.newHiresThisMonth }}</strong>
      </div>
      <div class="metric-card">
        <p>本月离职</p>
        <strong style="color: #ef4444">-{{ data.cards.leftThisMonth }}</strong>
      </div>
      <div class="metric-card">
        <p>本月预计薪资总计</p>
        <strong style="color: #f59e0b">¥{{ data.cards.totalSalaryExpected.toLocaleString() }}</strong>
      </div>
    </div>
    
    <div class="split-page" style="grid-template-columns: 2fr 1fr;">
      <section class="panel">
        <header class="panel-heading">
          <h2>人员流动趋势</h2>
        </header>
        <div ref="chartTrend" style="width: 100%; height: 400px;"></div>
      </section>
      
      <section class="panel">
        <header class="panel-heading">
          <h2>公司薪资结构占比</h2>
        </header>
        <div ref="chartStructure" style="width: 100%; height: 400px;"></div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.metric-grid {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}
.metric-card {
  min-height: 120px;
}
</style>
