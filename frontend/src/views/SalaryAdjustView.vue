<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { employeeApi, salaryAdjustApi } from '@/api/modules'
import type { EmployeeView, SalaryAdjust } from '@/types'
import ModalDialog from '@/components/ModalDialog.vue'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const adjusts = ref<SalaryAdjust[]>([])
const employees = ref<EmployeeView[]>([])
const showModal = ref(false)

const form = reactive({
  employeeId: '',
  newSalary: 0,
  reason: ''
})

onMounted(async () => {
  await load()
  const page = await employeeApi.page({ page: 1, size: 1000 })
  employees.value = page.records
})

async function load() {
  adjusts.value = await salaryAdjustApi.list()
}

function openAdd() {
  Object.assign(form, { employeeId: '', newSalary: 0, reason: '' })
  showModal.value = true
}

async function submit() {
  if (!form.employeeId || !form.newSalary) return
  await salaryAdjustApi.submit(form)
  showModal.value = false
  await load()
}

async function approve(adjustId: number, approved: boolean) {
  if (!confirm(`确认${approved ? '同意' : '拒绝'}该调薪申请？`)) return
  await salaryAdjustApi.approve(adjustId, approved)
  await load()
}

function getEmpName(id: number) {
  return employees.value.find(e => e.employeeId === id)?.name || id
}
</script>

<template>
  <div class="page-stack">
    <section class="panel">
      <header class="panel-heading">
        <div>
          <span>Salary Adjustment</span>
          <h1>员工调薪审核</h1>
        </div>
        <div class="toolbar">
          <button class="primary-button" @click="openAdd">发起调薪申请</button>
        </div>
      </header>

      <table class="data-table">
        <thead>
          <tr><th>员工姓名</th><th>原薪资</th><th>新薪资</th><th>调薪原因</th><th>状态</th><th>申请时间</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="item in adjusts" :key="item.adjustId">
            <td>{{ getEmpName(item.employeeId) }}</td>
            <td>¥ {{ item.oldSalary.toLocaleString() }}</td>
            <td><strong>¥ {{ item.newSalary.toLocaleString() }}</strong></td>
            <td>{{ item.reason }}</td>
            <td>
              <span :class="{
                'status-pending': item.approvalStatus === 'SUBMITTED',
                'status-on': item.approvalStatus === 'APPROVED',
                'status-off': item.approvalStatus === 'REJECTED'
              }">{{ item.approvalStatus === 'SUBMITTED' ? '待审核' : (item.approvalStatus === 'APPROVED' ? '已同意' : '已拒绝') }}</span>
            </td>
            <td>{{ new Date(item.createTime).toLocaleString() }}</td>
            <td class="table-actions">
              <button 
                v-if="item.approvalStatus === 'SUBMITTED' && auth.can('hr:salary:list')" 
                class="primary-button" 
                style="padding: 4px 10px; min-height: 28px;"
                @click="approve(item.adjustId, true)">同意</button>
              <button 
                v-if="item.approvalStatus === 'SUBMITTED' && auth.can('hr:salary:list')" 
                class="ghost-button" 
                style="padding: 4px 10px; min-height: 28px;"
                @click="approve(item.adjustId, false)">拒绝</button>
            </td>
          </tr>
          <tr v-if="adjusts.length === 0">
            <td colspan="7" style="text-align: center; color: #6b7280; padding: 20px;">暂无调薪申请记录</td>
          </tr>
        </tbody>
      </table>
    </section>

    <!-- 发起调薪 Modal -->
    <ModalDialog v-model="showModal" title="发起调薪申请" width="500px">
      <form id="salary-form" class="compact-form" style="padding: 0" @submit.prevent="submit">
        <label>
          选择员工
          <select v-model.number="form.employeeId" required>
            <option disabled value="">请选择要调薪的员工</option>
            <option v-for="emp in employees" :key="emp.employeeId" :value="emp.employeeId">
              {{ emp.name }} ({{ emp.employeeNo }}) - 当前薪资: ¥{{ emp.baseSalary }}
            </option>
          </select>
        </label>
        <label>目标薪资 (¥)<input v-model.number="form.newSalary" type="number" step="100" min="0" required /></label>
        <label>调薪原因<textarea v-model="form.reason" rows="3" required placeholder="请填写调薪依据..."></textarea></label>
      </form>
      <template #footer>
        <button class="ghost-button" @click="showModal = false">取消</button>
        <button form="salary-form" class="primary-button">提交申请</button>
      </template>
    </ModalDialog>
  </div>
</template>

<style scoped>
.status-pending { color: #f59e0b; background: #fffbeb; padding: 2px 8px; border-radius: 4px; font-size: 0.85rem; }
.status-on { color: #10b981; background: #ecfdf5; padding: 2px 8px; border-radius: 4px; font-size: 0.85rem; }
.status-off { color: #ef4444; background: #fef2f2; padding: 2px 8px; border-radius: 4px; font-size: 0.85rem; }
</style>