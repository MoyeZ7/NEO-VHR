<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { deptApi } from '@/api/modules'
import type { DeptNode } from '@/types'
import { useAuthStore } from '@/stores/auth'
import ModalDialog from '@/components/ModalDialog.vue'

const auth = useAuthStore()
const tree = ref<DeptNode[]>([])
const form = reactive({ deptId: 0, parentId: 0, deptName: '', leader: '', sort: 1, status: 1 })
const showModal = ref(false)

// 记录展开的节点 ID
const expandedKeys = ref<Set<number>>(new Set())

// 将树形数据打平，结合 expanded 状态，决定哪些行显示
const visibleNodes = computed(() => {
  const result: Array<{ node: DeptNode; depth: number; visible: boolean; hasChildren: boolean }> = []
  
  function traverse(nodes: DeptNode[], depth: number, parentVisible: boolean) {
    for (const node of nodes) {
      const hasChildren = node.children && node.children.length > 0
      // 默认顶级节点是展开的，否则根据 expandedKeys 决定
      // 为方便，我们初始全部折叠，或者全部展开。这里假设初始所有有子节点的都展开。
      if (!expandedKeys.value.has(node.deptId) && depth === 0 && !hasChildren) {
        // do nothing
      }
      
      const isExpanded = expandedKeys.value.has(node.deptId)
      result.push({
        node,
        depth,
        visible: parentVisible,
        hasChildren
      })
      if (hasChildren) {
        traverse(node.children, depth + 1, parentVisible && isExpanded)
      }
    }
  }
  
  traverse(tree.value, 0, true)
  return result.filter(n => n.visible)
})

const flatDepts = computed(() => {
  return [{ deptId: 0, deptName: '顶级部门 (无上级)', depth: 0 }, ...flattenDeptsSimple(tree.value)]
})

onMounted(load)

async function load() {
  const data = await deptApi.tree()
  tree.value = data
  // 初始化时展开第一层
  if (expandedKeys.value.size === 0) {
    data.forEach(d => {
      if (d.children?.length) expandedKeys.value.add(d.deptId)
    })
  }
}

function toggleExpand(deptId: number) {
  if (expandedKeys.value.has(deptId)) {
    expandedKeys.value.delete(deptId)
  } else {
    expandedKeys.value.add(deptId)
  }
}

function openAdd(parentId = 0) {
  reset()
  form.parentId = parentId
  showModal.value = true
}

function edit(node: DeptNode) {
  Object.assign(form, {
    deptId: node.deptId,
    parentId: node.parentId,
    deptName: node.deptName,
    leader: node.leader,
    sort: node.sort,
    status: node.status
  })
  showModal.value = true
}

function reset() {
  Object.assign(form, { deptId: 0, parentId: 0, deptName: '', leader: '', sort: 1, status: 1 })
}

async function save() {
  const payload = { parentId: form.parentId, deptName: form.deptName, leader: form.leader, sort: form.sort, status: form.status }
  if (form.deptId) await deptApi.update(form.deptId, payload)
  else await deptApi.create(payload)
  showModal.value = false
  if (!expandedKeys.value.has(form.parentId)) {
    expandedKeys.value.add(form.parentId)
  }
  await load()
}

async function remove(node: DeptNode) {
  if (!confirm(`确认删除 ${node.deptName} 及其所有子部门？`)) return
  await deptApi.remove(node.deptId)
  await load()
}

function flattenDeptsSimple(nodes: DeptNode[], depth = 0): Array<{ deptId: number; deptName: string; depth: number }> {
  return nodes.flatMap((node) => [
    { deptId: node.deptId, deptName: node.deptName, depth },
    ...flattenDeptsSimple(node.children || [], depth + 1)
  ])
}
</script>

<template>
  <div class="page-stack">
    <section class="panel">
      <header class="panel-heading">
        <div>
          <span>Organization</span>
          <h1>组织架构</h1>
        </div>
        <div class="toolbar">
          <button v-if="auth.can('sys:dept:add')" class="primary-button" @click="openAdd(0)">新增顶级部门</button>
        </div>
      </header>

      <div class="tree-list">
        <div 
          v-for="item in visibleNodes" 
          :key="item.node.deptId" 
          class="tree-row"
          :style="{ marginLeft: `${item.depth * 28}px` }"
        >
          <div class="tree-cell">
            <span 
              class="toggle-icon" 
              :class="{ 'has-child': item.hasChildren, 'expanded': expandedKeys.has(item.node.deptId) }"
              @click="item.hasChildren && toggleExpand(item.node.deptId)"
            >
              {{ item.hasChildren ? '▶' : '·' }}
            </span>
            <strong>{{ item.node.deptName }}</strong>
          </div>
          <span>{{ item.node.leader || '-' }}</span>
          <span :class="item.node.status === 1 ? 'status-on' : 'status-off'">
            {{ item.node.status === 1 ? '启用' : '停用' }}
          </span>
          <div class="table-actions">
            <button v-if="auth.can('sys:dept:add')" @click="openAdd(item.node.deptId)">添加下级</button>
            <button v-if="auth.can('sys:dept:edit')" @click="edit(item.node)">编辑</button>
            <button v-if="auth.can('sys:dept:remove')" @click="remove(item.node)">删除</button>
          </div>
        </div>
        <div v-if="tree.length === 0" style="text-align: center; color: #6b7280; padding: 20px;">
          暂无部门数据
        </div>
      </div>
    </section>

    <!-- 部门编辑/新增模态框 -->
    <ModalDialog v-model="showModal" :title="form.deptId ? '编辑部门' : '新增部门'" width="480px">
      <form id="dept-form" class="form-grid" style="padding: 0" @submit.prevent="save">
        <label>
          上级部门
          <select v-model.number="form.parentId">
            <option v-for="dept in flatDepts" :key="dept.deptId" :value="dept.deptId">
              {{ dept.deptId === 0 ? dept.deptName : `${'· '.repeat(dept.depth)}${dept.deptName}` }}
            </option>
          </select>
        </label>
        <label>部门名称<input v-model="form.deptName" required placeholder="如：研发中心" /></label>
        <label>负责人<input v-model="form.leader" placeholder="如：张三" /></label>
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
        <button form="dept-form" class="primary-button" :disabled="!auth.can('sys:dept:add') && !auth.can('sys:dept:edit')">保存</button>
      </template>
    </ModalDialog>
  </div>
</template>

<style scoped>
.tree-cell {
  display: flex;
  align-items: center;
}
.toggle-icon {
  display: inline-block;
  width: 20px;
  height: 20px;
  text-align: center;
  line-height: 20px;
  color: #9ca3af;
  font-size: 0.8rem;
  transition: transform 0.2s ease;
  user-select: none;
  margin-right: 6px;
}
.toggle-icon.has-child {
  color: #4b5563;
  cursor: pointer;
  background: #f3f4f6;
  border-radius: 4px;
}
.toggle-icon.has-child:hover {
  color: #2563eb;
  background: #e0e7ff;
}
.toggle-icon.expanded {
  transform: rotate(90deg);
}

.status-on {
  color: #10b981;
  background: #ecfdf5;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 0.85rem;
  justify-self: start;
}
.status-off {
  color: #ef4444;
  background: #fef2f2;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 0.85rem;
  justify-self: start;
}
</style>
