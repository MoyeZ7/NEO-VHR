<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { deptApi, employeeApi, positionApi } from '@/api/modules'
import type { DeptNode, EmployeeQuery, EmployeeView, Position } from '@/types'
import { useAuthStore } from '@/stores/auth'
import ModalDialog from '@/components/ModalDialog.vue'

const auth = useAuthStore()
const employees = ref<EmployeeView[]>([])
const total = ref(0)
const depts = ref<DeptNode[]>([])
const positions = ref<Position[]>([])
const query = reactive<EmployeeQuery>({ keyword: '', deptId: '', positionId: '', employmentStatus: 'ACTIVE', page: 1, size: 10 })

// 调动模态框控制
const showModal = ref(false)
const currentEmp = ref<EmployeeView | null>(null)
const transferForm = reactive({
  deptId: 0,
  positionId: 0
})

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

function openTransfer(row: EmployeeView) {
  currentEmp.value = row
  transferForm.deptId = row.deptId
  transferForm.positionId = row.positionId
  showModal.value = true
}

async function submitTransfer() {
  if (!currentEmp.value) return
  if (currentEmp.value.deptId === transferForm.deptId && currentEmp.value.positionId === transferForm.positionId) {
    alert('部门和职位未发生变更！')
    return
  }
  await employeeApi.update(currentEmp.value.employeeId, {
    deptId: transferForm.deptId,
    positionId: transferForm.positionId
  })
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
          <span>Employee Transfer</span>
          <h1>员工调动</h1>
        </div>
      </header>

      <form class="search-grid" @submit.prevent="load">
        <label>关键字<input v-model="query.keyword" placeholder="工号、姓名、手机号" /></label>
        <label>
          原部门
          <select v-model="query.deptId">
            <option value="">全部</option>
            <option v-for="dept in flatDepts" :key="dept.deptId" :value="dept.deptId">
              {{ `${'· '.repeat(dept.depth)}${dept.deptName}` }}
            </option>
          </select>
        </label>
        <label>
          原职位
          <select v-model="query.positionId">
            <option value="">全部</option>
            <option v-for="position in positions" :key="position.positionId" :value="position.positionId">{{ position.positionName }}</option>
          </select>
        </label>
        <button class="primary-button" style="margin-bottom: 2px;">查询</button>
      </form>

      <table class="data-table">
        <thead>
          <tr><th>工号</th><th>姓名</th><th>原部门</th><th>原职位</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="row in employees" :key="row.employeeId">
            <td>{{ row.employeeNo }}</td>
            <td>{{ row.name }}</td>
            <td>{{ row.deptName }}</td>
            <td>{{ row.positionName }}</td>
            <td class="table-actions">
              <button v-if="auth.can('hr:transfer:list')" @click="openTransfer(row)">发起调动</button>
            </td>
          </tr>
          <tr v-if="employees.length === 0">
            <td colspan="5" style="text-align: center; color: #6b7280; padding: 20px;">暂无员工数据</td>
          </tr>
        </tbody>
      </table>
      <footer class="table-footer">共 {{ total }} 条</footer>
    </section>

    <!-- 调动模态框 -->
    <ModalDialog v-model="showModal" title="员工岗位调动" width="500px">
      <div v-if="currentEmp" style="margin-bottom: 24px; padding: 16px; background: #f9fafb; border-radius: 8px;">
        <p style="margin: 0 0 8px; color: #111827; font-weight: 500;">当前员工：{{ currentEmp.name }} ({{ currentEmp.employeeNo }})</p>
        <p style="margin: 0; color: #6b7280; font-size: 0.9rem;">
          原岗位：{{ currentEmp.deptName }} - {{ currentEmp.positionName }}
        </p>
      </div>
      <form id="transfer-form" class="compact-form" style="padding: 0" @submit.prevent="submitTransfer">
        <label>
          新部门
          <select v-model.number="transferForm.deptId" required>
            <option v-for="dept in flatDepts" :key="dept.deptId" :value="dept.deptId">{{ `${'· '.repeat(dept.depth)}${dept.deptName}` }}</option>
          </select>
        </label>
        <label>
          新职位
          <select v-model.number="transferForm.positionId" required>
            <option v-for="position in positions" :key="position.positionId" :value="position.positionId">{{ position.positionName }}</option>
          </select>
        </label>
      </form>
      <template #footer>
        <button class="ghost-button" @click="showModal = false">取消</button>
        <button form="transfer-form" class="primary-button" :disabled="!auth.can('hr:transfer:list')">确认调动</button>
      </template>
    </ModalDialog>
  </div>
</template>
