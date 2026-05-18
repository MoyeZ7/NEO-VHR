<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { salaryRecordApi } from '@/api/modules'
import type { SalaryRecord } from '@/types'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const records = ref<SalaryRecord[]>([])

const query = reactive({
  year: new Date().getFullYear(),
  month: new Date().getMonth() + 1
})

const generating = ref(false)

onMounted(load)

async function load() {
  records.value = await salaryRecordApi.list(query.year, query.month)
}

async function generate() {
  if (!confirm(`确认要生成 ${query.year}年${query.month}月 的月末工资草稿吗？此操作将读取所有在职员工的薪资基础并生成数据。`)) return
  generating.value = true
  try {
    await salaryRecordApi.generate(query.year, query.month)
    await load()
  } catch (err: any) {
    alert(err.message || '生成失败')
  } finally {
    generating.value = false
  }
}
</script>

<template>
  <div class="page-stack">
    <section class="panel">
      <header class="panel-heading">
        <div>
          <span>Month-End Calculation Engine</span>
          <h1>月末处理引擎</h1>
        </div>
      </header>

      <form class="search-grid" style="grid-template-columns: 160px 160px auto;" @submit.prevent="load">
        <label>年份<input v-model.number="query.year" type="number" required /></label>
        <label>月份<input v-model.number="query.month" type="number" min="1" max="12" required /></label>
        <button class="primary-button" style="margin-bottom: 2px;">查看该月薪资</button>
      </form>

      <div class="dark-band" style="min-height: auto; padding: 24px 32px; border-radius: 12px; margin-bottom: 24px;" v-if="auth.can('salary:monthend:list')">
        <div>
          <h2 style="margin: 0; font-size: 1.5rem; color: #fff;">触发计算引擎</h2>
          <p style="margin-top: 8px; font-size: 0.95rem; color: #9ca3af;">引擎将根据员工绑定的账套、基准工资，以及考勤/绩效模块(若有)，自动生成当月所有在职员工的工资单草稿。</p>
        </div>
        <button class="primary-button" style="justify-self: end;" @click="generate" :disabled="generating">
          {{ generating ? '引擎计算中...' : '生成工资表草稿' }}
        </button>
      </div>

      <table class="data-table">
        <thead>
          <tr>
            <th>员工ID</th>
            <th>基本工资</th>
            <th>各项补贴</th>
            <th>奖金</th>
            <th>缺勤扣款</th>
            <th>五险一金</th>
            <th>个人所得税</th>
            <th>实发薪资</th>
            <th>状态</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in records" :key="row.recordId">
            <td>{{ row.employeeId }}</td>
            <td>¥{{ row.baseSalary.toLocaleString() }}</td>
            <td>¥{{ row.allowance.toLocaleString() }}</td>
            <td style="color: #10b981;">+¥{{ row.bonus.toLocaleString() }}</td>
            <td style="color: #ef4444;">-¥{{ row.deduction.toLocaleString() }}</td>
            <td>-¥{{ row.socialSecurity.toLocaleString() }}</td>
            <td>-¥{{ row.tax.toLocaleString() }}</td>
            <td><strong>¥{{ row.netSalary.toLocaleString() }}</strong></td>
            <td>
              <span class="status-badge" :class="'s-' + row.status">
                {{ row.status === 0 ? '草稿' : (row.status === 1 ? '待审核' : '已归档') }}
              </span>
            </td>
          </tr>
          <tr v-if="records.length === 0">
            <td colspan="9" style="text-align: center; color: #6b7280; padding: 20px;">该月份暂无生成的工资数据</td>
          </tr>
        </tbody>
      </table>
    </section>
  </div>
</template>

<style scoped>
.status-badge { padding: 4px 8px; border-radius: 4px; font-size: 0.8rem; font-weight: 500; }
.status-badge.s-0 { background: #f3f4f6; color: #4b5563; }
.status-badge.s-1 { background: #fffbeb; color: #d97706; }
.status-badge.s-2 { background: #ecfdf5; color: #059669; }
</style>
