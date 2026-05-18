<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { salaryRecordApi } from '@/api/modules'
import type { SalaryRecord } from '@/types'
import { useAuthStore } from '@/stores/auth'
import ModalDialog from '@/components/ModalDialog.vue'

const auth = useAuthStore()
const records = ref<SalaryRecord[]>([])

const query = reactive({
  year: new Date().getFullYear(),
  month: new Date().getMonth() + 1
})

const showModal = ref(false)
const form = reactive<Partial<SalaryRecord>>({})

onMounted(load)

async function load() {
  records.value = await salaryRecordApi.list(query.year, query.month)
}

function openEdit(record: SalaryRecord) {
  Object.assign(form, record)
  showModal.value = true
}

async function saveDraft() {
  if (form.recordId) {
    await salaryRecordApi.updateDraft(form.recordId, {
      bonus: form.bonus,
      deduction: form.deduction
    })
  }
  showModal.value = false
  await load()
}

// 批量提交审核：0 -> 1
async function submitForReview() {
  const drafts = records.value.filter(r => r.status === 0)
  if (drafts.length === 0) return alert('没有处于草稿状态的工资单可提交')
  if (!confirm(`确定将 ${query.year}年${query.month}月 的 ${drafts.length} 份工资草稿提交审核吗？`)) return
  await salaryRecordApi.updateStatus(query.year, query.month, 0, 1)
  await load()
}

// 批量审核通过并归档：1 -> 2
async function approveAll() {
  const pending = records.value.filter(r => r.status === 1)
  if (pending.length === 0) return alert('没有待审核的工资单')
  if (!confirm(`确定通过并归档 ${query.year}年${query.month}月 的 ${pending.length} 份工资单吗？此操作不可逆！`)) return
  await salaryRecordApi.updateStatus(query.year, query.month, 1, 2)
  await load()
}

// 批量驳回：1 -> 0
async function rejectAll() {
  const pending = records.value.filter(r => r.status === 1)
  if (pending.length === 0) return alert('没有待审核的工资单')
  if (!confirm(`确定驳回所有待审核工资单吗？它们将退回草稿状态。`)) return
  await salaryRecordApi.updateStatus(query.year, query.month, 1, 0)
  await load()
}

</script>

<template>
  <div class="page-stack">
    <section class="panel">
      <header class="panel-heading">
        <div>
          <span>Salary Record & Workflow</span>
          <h1>工资表管理</h1>
        </div>
        <div class="toolbar" v-if="auth.can('salary:table:list')">
          <button class="primary-button" @click="submitForReview" v-if="records.some(r => r.status === 0)">批量提交审核</button>
          <button class="success-button" @click="approveAll" v-if="records.some(r => r.status === 1)">全部审核通过 (归档)</button>
          <button class="danger-button" @click="rejectAll" v-if="records.some(r => r.status === 1)">全部驳回</button>
        </div>
      </header>

      <form class="search-grid" style="grid-template-columns: 160px 160px auto;" @submit.prevent="load">
        <label>年份<input v-model.number="query.year" type="number" required /></label>
        <label>月份<input v-model.number="query.month" type="number" min="1" max="12" required /></label>
        <button class="primary-button" style="margin-bottom: 2px;">查询管理</button>
      </form>

      <table class="data-table">
        <thead>
          <tr>
            <th>员工ID</th>
            <th>基本工资</th>
            <th>各项补贴</th>
            <th>奖金调整</th>
            <th>扣款调整</th>
            <th>五险一金</th>
            <th>个税</th>
            <th>实发薪资</th>
            <th>状态</th>
            <th>操作</th>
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
            <td class="table-actions">
              <button v-if="row.status === 0 && auth.can('salary:table:list')" @click="openEdit(row)">微调数据</button>
              <span v-else style="color: #9ca3af; font-size: 0.85rem;">不可修改</span>
            </td>
          </tr>
          <tr v-if="records.length === 0">
            <td colspan="10" style="text-align: center; color: #6b7280; padding: 20px;">该月份暂无生成的工资数据</td>
          </tr>
        </tbody>
      </table>
    </section>

    <!-- 微调模态框 -->
    <ModalDialog v-model="showModal" title="微调工资单 (草稿状态)" width="450px">
      <form id="draft-form" class="compact-form" style="padding: 0" @submit.prevent="saveDraft">
        <label>奖金 / 补发款 (¥)<input v-model.number="form.bonus" type="number" step="0.01" min="0" required /></label>
        <label>缺勤 / 扣款 (¥)<input v-model.number="form.deduction" type="number" step="0.01" min="0" required /></label>
        <p style="font-size: 0.85rem; color: #6b7280; margin-top: 8px;">* 修改后系统将自动重算个税及实发薪资</p>
      </form>
      <template #footer>
        <button class="ghost-button" @click="showModal = false">取消</button>
        <button form="draft-form" class="primary-button">保存修改</button>
      </template>
    </ModalDialog>
  </div>
</template>

<style scoped>
.status-badge { padding: 4px 8px; border-radius: 4px; font-size: 0.8rem; font-weight: 500; }
.status-badge.s-0 { background: #f3f4f6; color: #4b5563; }
.status-badge.s-1 { background: #fffbeb; color: #d97706; }
.status-badge.s-2 { background: #ecfdf5; color: #059669; }

.success-button { background: #10b981; color: white; border: none; padding: 0 16px; border-radius: 999px; cursor: pointer; display: inline-flex; align-items: center; min-height: 44px; font-weight: 500;}
.success-button:hover { background: #059669; }

.danger-button { background: #ef4444; color: white; border: none; padding: 0 16px; border-radius: 999px; cursor: pointer; display: inline-flex; align-items: center; min-height: 44px; font-weight: 500;}
.danger-button:hover { background: #dc2626; }
</style>
