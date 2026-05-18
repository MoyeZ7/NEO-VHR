<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { deptApi, employeeApi, positionApi } from '@/api/modules'
import type { DeptNode, Employee, EmployeeQuery, EmployeeView, Position } from '@/types'
import { useAuthStore } from '@/stores/auth'
import ModalDialog from '@/components/ModalDialog.vue'

const auth = useAuthStore()
const employees = ref<EmployeeView[]>([])
const total = ref(0)
const depts = ref<DeptNode[]>([])
const positions = ref<Position[]>([])
const importing = ref(false)
const query = reactive<EmployeeQuery>({ keyword: '', deptId: '', positionId: '', employmentStatus: '', page: 1, size: 10 })

// 模态框控制
const showModal = ref(false)
const form = reactive<Partial<Employee>>({ employeeId: 0, employeeNo: '', name: '', gender: '男', phone: '', email: '', hireDate: '', employmentStatus: 'ACTIVE', deptId: undefined, positionId: undefined, baseSalary: 0 })

const flatDepts = computed(() => flattenDepts(depts.value))

onMounted(async () => {
  await Promise.all([load(), loadOptions()])
})

async function loadOptions() {
  depts.value = await deptApi.tree()
  positions.value = await positionApi.list()
}

async function load() {
  const page = await employeeApi.page(query)
  employees.value = page.records
  total.value = page.total
}

function openAdd() {
  reset()
  showModal.value = true
}

function edit(row: EmployeeView) {
  Object.assign(form, row)
  showModal.value = true
}

function reset() {
  Object.assign(form, { employeeId: 0, employeeNo: '', name: '', gender: '男', phone: '', email: '', hireDate: '', employmentStatus: 'ACTIVE', deptId: undefined, positionId: undefined, baseSalary: 0 })
}

async function save() {
  if (form.employeeId) await employeeApi.update(Number(form.employeeId), form)
  else await employeeApi.create(form)
  showModal.value = false
  await load()
}

async function remove(row: EmployeeView) {
  if (!confirm(`确认删除 ${row.name}？`)) return
  await employeeApi.remove(row.employeeId)
  await load()
}

async function onImport(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return
  importing.value = true
  try {
    await employeeApi.import(file)
    await load()
  } finally {
    importing.value = false
    input.value = ''
  }
}

async function exportExcel() {
  const response = await employeeApi.export(query)
  const url = URL.createObjectURL(response.data)
  const link = document.createElement('a')
  link.href = url
  link.download = 'neo-vhr-employees.xlsx'
  link.click()
  URL.revokeObjectURL(url)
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
          <span>Employee</span>
          <h1>员工档案</h1>
        </div>
        <div class="toolbar">
          <button v-if="auth.can('hr:employee:add')" class="primary-button" @click="openAdd">新增员工</button>
          <label v-if="auth.can('hr:employee:import')" class="file-button ghost-button">
            {{ importing ? '导入中' : '导入' }}
            <input type="file" accept=".xlsx,.xls" @change="onImport" style="display: none" />
          </label>
          <button v-if="auth.can('hr:employee:export')" class="ghost-button" @click="exportExcel">导出</button>
        </div>
      </header>

      <form class="search-grid" @submit.prevent="load">
        <label>关键字<input v-model="query.keyword" placeholder="工号、姓名、手机号" /></label>
        <label>
          部门
          <select v-model="query.deptId">
            <option value="">全部</option>
            <option v-for="dept in flatDepts" :key="dept.deptId" :value="dept.deptId">
              {{ `${'· '.repeat(dept.depth)}${dept.deptName}` }}
            </option>
          </select>
        </label>
        <label>
          职位
          <select v-model="query.positionId">
            <option value="">全部</option>
            <option v-for="position in positions" :key="position.positionId" :value="position.positionId">{{ position.positionName }}</option>
          </select>
        </label>
        <label>
          状态
          <select v-model="query.employmentStatus">
            <option value="">全部</option>
            <option value="ACTIVE">在职</option>
            <option value="LEFT">离职</option>
          </select>
        </label>
        <button class="primary-button">查询</button>
      </form>

      <table class="data-table">
        <thead>
          <tr><th>工号</th><th>姓名</th><th>部门</th><th>职位</th><th>基础薪资</th><th>状态</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="row in employees" :key="row.employeeId">
            <td>{{ row.employeeNo }}</td>
            <td>{{ row.name }}</td>
            <td>{{ row.deptName }}</td>
            <td>{{ row.positionName }}</td>
            <td>¥ {{ row.baseSalary?.toLocaleString('zh-CN', { minimumFractionDigits: 2 }) || '0.00' }}</td>
            <td><span :class="row.employmentStatus === 'ACTIVE' ? 'status-on' : 'status-off'">{{ row.employmentStatus === 'ACTIVE' ? '在职' : '离职' }}</span></td>
            <td class="table-actions">
              <button v-if="auth.can('hr:employee:edit')" @click="edit(row)">编辑</button>
              <button v-if="auth.can('hr:employee:remove')" @click="remove(row)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
      <footer class="table-footer">共 {{ total }} 条</footer>
    </section>

    <!-- 员工编辑/新增模态框 -->
    <ModalDialog v-model="showModal" :title="form.employeeId ? '编辑员工' : '新增员工'" width="600px">
      <form id="employee-form" class="form-grid" style="padding: 0" @submit.prevent="save">
        <label>工号<input v-model="form.employeeNo" required /></label>
        <label>姓名<input v-model="form.name" required /></label>
        <label>性别<select v-model="form.gender"><option>男</option><option>女</option></select></label>
        <label>手机号<input v-model="form.phone" /></label>
        <label>邮箱<input v-model="form.email" type="email" /></label>
        <label>入职日期<input v-model="form.hireDate" type="date" /></label>
        <label>
          部门
          <select v-model.number="form.deptId" required>
            <option v-for="dept in flatDepts" :key="dept.deptId" :value="dept.deptId">{{ `${'· '.repeat(dept.depth)}${dept.deptName}` }}</option>
          </select>
        </label>
        <label>
          职位
          <select v-model.number="form.positionId" required>
            <option v-for="position in positions" :key="position.positionId" :value="position.positionId">{{ position.positionName }}</option>
          </select>
        </label>
        <label>状态<select v-model="form.employmentStatus"><option value="ACTIVE">在职</option><option value="LEFT">离职</option></select></label>
        <label style="grid-column: span 3">基础薪资 (¥)
          <input v-model.number="form.baseSalary" type="number" step="0.01" min="0" :disabled="!!form.employeeId" />
          <span v-if="form.employeeId" style="color: #ef4444; font-size: 0.8rem; font-weight: normal;">* 员工薪资不支持直接修改。调薪需要通过【员工调薪】模块获得批准才可以变动。</span>
        </label>
      </form>
      <template #footer>
        <button class="ghost-button" @click="showModal = false">取消</button>
        <button form="employee-form" class="primary-button" :disabled="!auth.can('hr:employee:add') && !auth.can('hr:employee:edit')">保存</button>
      </template>
    </ModalDialog>
  </div>
</template>

<style scoped>
.status-on {
  color: #10b981;
  background: #ecfdf5;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 0.85rem;
}
.status-off {
  color: #ef4444;
  background: #fef2f2;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 0.85rem;
}
</style>

