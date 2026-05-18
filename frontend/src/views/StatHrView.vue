<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { statApi } from '@/api/modules'
import * as echarts from 'echarts'

const data = ref<any>(null)
const chartGender = ref<HTMLElement | null>(null)
const chartEdu = ref<HTMLElement | null>(null)
const chartAge = ref<HTMLElement | null>(null)
const chartDept = ref<HTMLElement | null>(null)

onMounted(async () => {
  data.value = await statApi.hr()
  renderGender()
  renderEdu()
  renderAge()
  renderDept()
})

function renderGender() {
  if (!chartGender.value || !data.value) return
  const myChart = echarts.init(chartGender.value)
  myChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    color: ['#3b82f6', '#ec4899'],
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data: data.value.gender
    }]
  })
  window.addEventListener('resize', () => myChart.resize())
}

function renderEdu() {
  if (!chartEdu.value || !data.value) return
  const myChart = echarts.init(chartEdu.value)
  myChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    color: ['#10b981', '#f59e0b', '#8b5cf6'],
    series: [{
      type: 'pie',
      radius: '65%',
      data: data.value.education
    }]
  })
  window.addEventListener('resize', () => myChart.resize())
}

function renderAge() {
  if (!chartAge.value || !data.value) return
  const myChart = echarts.init(chartAge.value)
  myChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: 'bottom' },
    series: [{
      type: 'pie',
      roseType: 'area',
      radius: [20, 100],
      itemStyle: { borderRadius: 8 },
      data: data.value.age
    }]
  })
  window.addEventListener('resize', () => myChart.resize())
}

function renderDept() {
  if (!chartDept.value || !data.value) return
  const myChart = echarts.init(chartDept.value)
  myChart.setOption({
    tooltip: { trigger: 'item' },
    series: [{
      type: 'treemap',
      data: data.value.department,
      roam: false,
      label: { show: true, formatter: '{b}\n({c}人)' }
    }]
  })
  window.addEventListener('resize', () => myChart.resize())
}
</script>

<template>
  <div class="page-stack">
    <div class="metric-grid" style="grid-template-columns: 1fr 1fr;">
      <section class="panel">
        <header class="panel-heading"><h2>男女比例</h2></header>
        <div ref="chartGender" style="height: 300px;"></div>
      </section>

      <section class="panel">
        <header class="panel-heading"><h2>学历分布</h2></header>
        <div ref="chartEdu" style="height: 300px;"></div>
      </section>

      <section class="panel">
        <header class="panel-heading"><h2>年龄段分布 (玫瑰图)</h2></header>
        <div ref="chartAge" style="height: 350px;"></div>
      </section>

      <section class="panel">
        <header class="panel-heading"><h2>各部门人数分布 (TreeMap)</h2></header>
        <div ref="chartDept" style="height: 350px;"></div>
      </section>
    </div>
  </div>
</template>
