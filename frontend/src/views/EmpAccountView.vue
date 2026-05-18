<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { employeeApi, salarySuitApi, salaryEmpSuitApi, deptApi } from '@/api/modules'
import type { EmployeeView, SalarySuit, SalaryEmpSuit, DeptNode } from '@/types'
import ModalDialog from '@/components/ModalDialog.vue'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const employees = ref<EmployeeView[]>([])
const suits = ref<SalarySuit[]>([])
const empSuits = ref<SalaryEmpSuit[]>([])
const depts = ref<DeptNode[]>([])

const query = reactive({ keyword: '', deptId: '', page: 1, size: 100 })
const showModal = ref(false)

const form = reactive({
  employeeId: 0,
  suitId: 0
})

const currentEmpName = ref('')

const flatDepts = computed(() => flattenDepts(depts.value))

onMounted(async () => {
  depts.value = await deptApi.tree()
  suits.value = await salarySuitApi.list()
  await load()
})

async function load() {
  const page = await employeeApi.page(query as any)
  employees.value = page.records
  empSuits.value = await salaryEmpSuitApi.list()
}

function getSuitName(employeeId: number) {
  const mapping = empSuits.value.find(m => m.employeeId === employeeId)
  if (!mapping) return '未设置'
  const suit = suits.value.find(s => s.suitId === mapping.suitId)
  return suit ? suit.suitName : '未知账套'
}

function openSetting(emp: EmployeeView) {
  currentEmpName.value = emp.name
  const mapping = empSuits.value.find(m => m.employeeId === emp.employeeId)
  form.employeeId = emp.employeeId
  form.suitId = mapping ? mapping.suitId : (suits.value.length > 0 ? suits.value[0].suitId : 0)
  showModal.value = true
}

async function save() {
  await salaryEmpSuitApi.save({ employeeId: form.employeeId, suitId: form.suitId })
  showModal.value = false
  await load()
}

function flattenDepts(nodes: DeptNode[], depth = 0): Array<DeptNode & { depth: number }> {
  return nodes.flatMap((node) => [{ ...node, depth }, ...flattenDepts(node.children || [], depth + 1)])
}
</script>

<template>
  <div class="page-stack">
    <section class="panel">
      <header class="panel-heading">
        <div>
          <span>Employee Suit Binding</span>
          <h1>员工账套设置</h1>
        </div>
      </header>

      <form class="search-grid" style="grid-template-columns: 1fr 1fr auto;" @submit.prevent="load">
        <label>关键字<input v-model="query.keyword" placeholder="工号、姓名" /></label>
        <label>
          部门
          <select v-model="query.deptId">
            <option value="">全部</option>
            <option v-for="dept in flatDepts" :key="dept.deptId" :value="dept.deptId">
              {{ `${'· '.repeat(dept.depth)}${dept.deptName}` }}
            </option>
          </select>
        </label>
        <button class="primary-button" style="margin-bottom: 2px;">查询</button>
      </form>

      <table class="data-table">
        <thead>
          <tr>
            <th>工号</th>
            <th>姓名</th>
            <th>部门</th>
            <th>基础工资</th>
            <th>当前绑定账套</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="emp in employees" :key="emp.employeeId">
            <td>{{ emp.employeeNo }}</td>
            <td>{{ emp.name }}</td>
            <td>{{ emp.deptName }}</td>
            <td>¥ {{ emp.baseSalary?.toLocaleString() || '0.00' }}</td>
            <td>
              <span class="suit-badge" :class="{'no-suit': getSuitName(emp.employeeId) === '未设置'}">
                {{ getSuitName(emp.employeeId) }}
              </span>
            </td>
            <td class="table-actions">
              <button v-if="auth.can('salary:empAccount:list')" @click="openSetting(emp)">设置账套</button>
            </td>
          </tr>
          <tr v-if="employees.length === 0">
            <td colspan="6" style="text-align: center; color: #6b7280; padding: 20px;">暂无员工数据</td>
          </tr>
        </tbody>
      </table>
    </section>

    <!-- 设置账套模态框 -->
    <ModalDialog v-model="showModal" title="设置员工账套" width="450px">
      <div style="margin-bottom: 20px; font-weight: 500;">
        员工：<span style="color: #2563eb;">{{ currentEmpName }}</span>
      </div>
      <form id="setting-form" class="compact-form" style="padding: 0" @submit.prevent="save">
        <label>
          选择账套模板
          <select v-model.number="form.suitId" required>
            <option v-for="suit in suits" :key="suit.suitId" :value="suit.suitId">{{ suit.suitName }}</option>
          </select>
        </label>
      </form>
      <template #footer>
        <button class="ghost-button" @click="showModal = false">取消</button>
        <button form="setting-form" class="primary-button">保存绑定</button>
      </template>
    </ModalDialog>
  </div>
</template>

<style scoped>
.suit-badge {
  background: #e0e7ff;
  color: #4338ca;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 0.85rem;
  font-weight: 500;
}
.suit-badge.no-suit {
  background: #f3f4f6;
  color: #6b7280;
}
</style>
