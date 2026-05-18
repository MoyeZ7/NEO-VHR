<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { positionApi } from '@/api/modules'
import type { Position } from '@/types'
import { useAuthStore } from '@/stores/auth'
import ModalDialog from '@/components/ModalDialog.vue'

const auth = useAuthStore()
const positions = ref<Position[]>([])
const form = reactive({ positionId: 0, positionCode: '', positionName: '', sort: 1, status: 1 })
const showModal = ref(false)

onMounted(load)

async function load() {
  positions.value = await positionApi.list()
}

function openAdd() {
  reset()
  showModal.value = true
}

function edit(position: Position) {
  Object.assign(form, position)
  showModal.value = true
}

function reset() {
  Object.assign(form, { positionId: 0, positionCode: '', positionName: '', sort: 1, status: 1 })
}

async function save() {
  const payload = { positionCode: form.positionCode, positionName: form.positionName, sort: form.sort, status: form.status }
  if (form.positionId) await positionApi.update(form.positionId, payload)
  else await positionApi.create(payload)
  showModal.value = false
  await load()
}

async function remove(position: Position) {
  if (!confirm(`确认删除 ${position.positionName}？`)) return
  await positionApi.remove(position.positionId)
  await load()
}
</script>

<template>
  <div class="page-stack">
    <section class="panel">
      <header class="panel-heading">
        <div>
          <span>Position</span>
          <h1>职位管理</h1>
        </div>
        <div class="toolbar">
          <button v-if="auth.can('sys:position:add')" class="primary-button" @click="openAdd">新增职位</button>
        </div>
      </header>
      <table class="data-table">
        <thead>
          <tr><th>职位编码</th><th>职位名称</th><th>排序</th><th>状态</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="position in positions" :key="position.positionId">
            <td><span class="code-badge">{{ position.positionCode }}</span></td>
            <td><strong>{{ position.positionName }}</strong></td>
            <td>{{ position.sort }}</td>
            <td><span :class="position.status === 1 ? 'status-on' : 'status-off'">{{ position.status === 1 ? '启用' : '停用' }}</span></td>
            <td class="table-actions">
              <button v-if="auth.can('sys:position:edit')" @click="edit(position)">编辑</button>
              <button v-if="auth.can('sys:position:remove')" @click="remove(position)">删除</button>
            </td>
          </tr>
          <tr v-if="positions.length === 0">
            <td colspan="5" style="text-align: center; color: #6b7280; padding: 20px;">暂无职位数据</td>
          </tr>
        </tbody>
      </table>
    </section>

    <!-- 职位编辑/新增模态框 -->
    <ModalDialog v-model="showModal" :title="form.positionId ? '编辑职位' : '新增职位'" width="450px">
      <form id="position-form" class="form-grid" style="padding: 0" @submit.prevent="save">
        <label>职位编码<input v-model="form.positionCode" required placeholder="如：HRBP" /></label>
        <label>职位名称<input v-model="form.positionName" required placeholder="如：人事专员" /></label>
        <label>排序<input v-model.number="form.sort" type="number" min="0" /></label>
        <label>
          状态
          <select v-model.number="form.status">
            <option :value="1">启用</option>
            <option :value="0">停用</option>
          </select>
        </label>
      </form>
      <template #footer>
        <button class="ghost-button" @click="showModal = false">取消</button>
        <button form="position-form" class="primary-button" :disabled="!auth.can('sys:position:add') && !auth.can('sys:position:edit')">保存</button>
      </template>
    </ModalDialog>
  </div>
</template>

<style scoped>
.code-badge {
  background: #f3f4f6;
  padding: 4px 8px;
  border-radius: 4px;
  font-family: monospace;
  color: #374151;
}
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
