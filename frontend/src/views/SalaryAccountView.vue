<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { salarySuitApi } from '@/api/modules'
import type { SalarySuit } from '@/types'
import { useAuthStore } from '@/stores/auth'
import ModalDialog from '@/components/ModalDialog.vue'

const auth = useAuthStore()
const suits = ref<SalarySuit[]>([])
const showModal = ref(false)

const form = reactive<Partial<SalarySuit>>({
  suitId: 0,
  suitName: '',
  transportAllowance: 0,
  foodAllowance: 0,
  medicalBase: 0,
  medicalRatio: 0,
  pensionBase: 0,
  pensionRatio: 0
})

onMounted(load)

async function load() {
  suits.value = await salarySuitApi.list()
}

function openAdd() {
  Object.assign(form, { suitId: 0, suitName: '', transportAllowance: 0, foodAllowance: 0, medicalBase: 0, medicalRatio: 0, pensionBase: 0, pensionRatio: 0 })
  showModal.value = true
}

function edit(row: SalarySuit) {
  Object.assign(form, row)
  showModal.value = true
}

async function save() {
  if (form.suitId) await salarySuitApi.update(form.suitId, form)
  else await salarySuitApi.create(form)
  showModal.value = false
  await load()
}

async function remove(row: SalarySuit) {
  if (!confirm(`确认删除账套 ${row.suitName}？`)) return
  await salarySuitApi.remove(row.suitId!)
  await load()
}
</script>

<template>
  <div class="page-stack">
    <section class="panel">
      <header class="panel-heading">
        <div>
          <span>Salary Suit Management</span>
          <h1>工资账套管理</h1>
        </div>
        <div class="toolbar">
          <button v-if="auth.can('salary:account:list')" class="primary-button" @click="openAdd">新增账套</button>
        </div>
      </header>
      <table class="data-table">
        <thead>
          <tr>
            <th>账套名称</th>
            <th>交通补贴</th>
            <th>餐饮补贴</th>
            <th>医疗基数/比例</th>
            <th>养老基数/比例</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in suits" :key="row.suitId">
            <td><strong>{{ row.suitName }}</strong></td>
            <td>¥ {{ row.transportAllowance.toLocaleString() }}</td>
            <td>¥ {{ row.foodAllowance.toLocaleString() }}</td>
            <td>¥ {{ row.medicalBase.toLocaleString() }} / {{ (row.medicalRatio * 100).toFixed(1) }}%</td>
            <td>¥ {{ row.pensionBase.toLocaleString() }} / {{ (row.pensionRatio * 100).toFixed(1) }}%</td>
            <td class="table-actions">
              <button v-if="auth.can('salary:account:list')" @click="edit(row)">编辑</button>
              <button v-if="auth.can('salary:account:list')" @click="remove(row)">删除</button>
            </td>
          </tr>
          <tr v-if="suits.length === 0">
            <td colspan="6" style="text-align: center; color: #6b7280; padding: 20px;">暂无账套数据</td>
          </tr>
        </tbody>
      </table>
    </section>

    <!-- 编辑/新增模态框 -->
    <ModalDialog v-model="showModal" :title="form.suitId ? '编辑工资账套' : '新增工资账套'" width="550px">
      <form id="suit-form" class="form-grid" style="padding: 0; grid-template-columns: 1fr 1fr;" @submit.prevent="save">
        <label style="grid-column: span 2;">账套名称<input v-model="form.suitName" required placeholder="例如：全额五险一金账套" /></label>
        
        <label>交通补贴 (¥)<input v-model.number="form.transportAllowance" type="number" step="0.01" min="0" required /></label>
        <label>餐饮补贴 (¥)<input v-model.number="form.foodAllowance" type="number" step="0.01" min="0" required /></label>
        
        <label>医疗保险基数 (¥)<input v-model.number="form.medicalBase" type="number" step="0.01" min="0" required /></label>
        <label>医疗保险比率 (0~1)<input v-model.number="form.medicalRatio" type="number" step="0.001" min="0" max="1" required placeholder="如 0.02" /></label>
        
        <label>养老保险基数 (¥)<input v-model.number="form.pensionBase" type="number" step="0.01" min="0" required /></label>
        <label>养老保险比率 (0~1)<input v-model.number="form.pensionRatio" type="number" step="0.001" min="0" max="1" required placeholder="如 0.08" /></label>
      </form>
      <template #footer>
        <button class="ghost-button" @click="showModal = false">取消</button>
        <button form="suit-form" class="primary-button">保存配置</button>
      </template>
    </ModalDialog>
  </div>
</template>
