<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { salaryRecordApi, employeeApi } from '@/api/modules'
import type { SalaryRecord, EmployeeView } from '@/types'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const records = ref<SalaryRecord[]>([])
const employees = ref<EmployeeView[]>([])

const query = reactive({
  year: new Date().getFullYear(),
  month: new Date().getMonth() + 1
})

onMounted(async () => {
  // 如果是管理员，加载一下员工字典用来翻译 ID
  if (auth.can('salary:query:list')) {
    const page = await employeeApi.page({ page: 1, size: 1000 })
    employees.value = page.records
  }
  await load()
})

async function load() {
  records.value = await salaryRecordApi.list(query.year, query.month)
}

function getEmpName(id: number) {
  if (!auth.can('salary:query:list')) return auth.user?.nickname
  return employees.value.find(e => e.employeeId === id)?.name || id
}

function exportData() {
  alert('报表导出模块正在接入财务系统，敬请期待。')
}
</script>

<template>
  <div class="page-stack">
    <section class="panel">
      <header class="panel-heading">
        <div>
          <span>Salary Data Query</span>
          <h1>工资表查询</h1>
        </div>
        <div class="toolbar" v-if="auth.can('salary:query:list')">
          <button class="ghost-button" @click="exportData">全量导出对账 Excel</button>
        </div>
      </header>

      <form class="search-grid" style="grid-template-columns: 160px 160px auto;" @submit.prevent="load">
        <label>年份<input v-model.number="query.year" type="number" required /></label>
        <label>月份<input v-model.number="query.month" type="number" min="1" max="12" required /></label>
        <button class="primary-button" style="margin-bottom: 2px;">检索</button>
      </form>

      <table class="data-table">
        <thead>
          <tr>
            <th>员工</th>
            <th>基本工资</th>
            <th>各项补贴</th>
            <th>奖金</th>
            <th>扣款</th>
            <th>五险一金</th>
            <th>个税</th>
            <th>实发薪资</th>
            <th>状态</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in records" :key="row.recordId">
            <td><strong>{{ getEmpName(row.employeeId) }}</strong></td>
            <td>¥{{ row.baseSalary.toLocaleString() }}</td>
            <td>¥{{ row.allowance.toLocaleString() }}</td>
            <td style="color: #10b981;">+¥{{ row.bonus.toLocaleString() }}</td>
            <td style="color: #ef4444;">-¥{{ row.deduction.toLocaleString() }}</td>
            <td>-¥{{ row.socialSecurity.toLocaleString() }}</td>
            <td>-¥{{ row.tax.toLocaleString() }}</td>
            <td><strong>¥{{ row.netSalary.toLocaleString() }}</strong></td>
            <td>
              <span class="status-badge s-2">已归档</span>
            </td>
          </tr>
          <tr v-if="records.length === 0">
            <td colspan="9" style="text-align: center; color: #6b7280; padding: 20px;">暂无查询结果 (或数据尚未归档)</td>
          </tr>
        </tbody>
      </table>
    </section>
  </div>
</template>

<style scoped>
.status-badge { padding: 4px 8px; border-radius: 4px; font-size: 0.8rem; font-weight: 500; }
.status-badge.s-2 { background: #ecfdf5; color: #059669; }
</style>
