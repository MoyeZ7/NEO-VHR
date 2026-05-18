<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { leaveApi } from '@/api/modules'
import type { LeaveRecord, LeaveTask, LeaveHistory } from '@/types'
import ModalDialog from '@/components/ModalDialog.vue'

const leaves = ref<LeaveRecord[]>([])
const tasks = ref<LeaveTask[]>([])

// 提交申请 Modal
const showApplyModal = ref(false)
const applyForm = reactive({ startDate: '', endDate: '', reason: '' })

// 审批 Modal
const showApproveModal = ref(false)
const approveForm = reactive({ taskId: '', approved: true, comment: '' })

// 历史记录 Modal
const showHistoryModal = ref(false)
const histories = ref<LeaveHistory[]>([])

onMounted(load)

async function load() {
  const [mineRes, tasksRes] = await Promise.all([
    leaveApi.mine(),
    leaveApi.tasks().catch(() => [])
  ])
  leaves.value = mineRes
  tasks.value = tasksRes
}

function openApply() {
  Object.assign(applyForm, { startDate: '', endDate: '', reason: '' })
  showApplyModal.value = true
}

async function submitApply() {
  await leaveApi.submit(applyForm)
  showApplyModal.value = false
  await load()
}

function openApprove(taskId: string, approved: boolean) {
  Object.assign(approveForm, { taskId, approved, comment: '' })
  showApproveModal.value = true
}

async function submitApprove() {
  await leaveApi.approve(approveForm.taskId, approveForm.approved, approveForm.comment)
  showApproveModal.value = false
  await load()
}

async function viewHistory(processInstanceId: string) {
  histories.value = await leaveApi.history(processInstanceId)
  showHistoryModal.value = true
}
</script>

<template>
  <div class="page-stack">
    <section class="panel mb-4" v-if="tasks.length > 0">
      <header class="panel-heading">
        <div>
          <span>To Do</span>
          <h2>待办任务</h2>
        </div>
      </header>
      <table class="data-table">
        <thead>
          <tr><th>申请人ID</th><th>日期</th><th>原因</th><th>创建时间</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="task in tasks" :key="task.taskId">
            <td>{{ task.leave.userId }}</td>
            <td>{{ task.leave.startDate }} 至 {{ task.leave.endDate }}</td>
            <td>{{ task.leave.reason }}</td>
            <td>{{ new Date(task.createTime).toLocaleString() }}</td>
            <td class="table-actions">
              <button class="primary-button" @click="openApprove(task.taskId, true)">同意</button>
              <button class="danger-button" @click="openApprove(task.taskId, false)">拒绝</button>
            </td>
          </tr>
        </tbody>
      </table>
    </section>

    <section class="panel">
      <header class="panel-heading">
        <div>
          <span>My Requests</span>
          <h2>我的请假单</h2>
        </div>
        <div class="toolbar">
          <button class="primary-button" @click="openApply">新增申请</button>
        </div>
      </header>
      <table class="data-table">
        <thead>
          <tr><th>日期</th><th>原因</th><th>状态</th><th>流程实例</th><th>操作</th></tr>
        </thead>
        <tbody>
          <tr v-for="leave in leaves" :key="leave.leaveId">
            <td>{{ leave.startDate }} 至 {{ leave.endDate }}</td>
            <td>{{ leave.reason }}</td>
            <td>
              <span :class="{'text-success': leave.approvalStatus === 'APPROVED', 'text-error': leave.approvalStatus === 'REJECTED'}">
                {{ leave.approvalStatus }}
              </span>
            </td>
            <td>{{ leave.processInstanceId }}</td>
            <td class="table-actions">
              <button @click="viewHistory(leave.processInstanceId)">审批记录</button>
            </td>
          </tr>
        </tbody>
      </table>
    </section>

    <!-- 提交申请 Modal -->
    <ModalDialog v-model="showApplyModal" title="发起请假申请" width="500px">
      <form id="apply-form" class="form-grid" style="padding: 0" @submit.prevent="submitApply">
        <label>开始日期<input v-model="applyForm.startDate" type="date" required /></label>
        <label>结束日期<input v-model="applyForm.endDate" type="date" required /></label>
        <label>原因<textarea v-model="applyForm.reason" rows="4" required placeholder="请详细描述请假原因..." /></label>
      </form>
      <template #footer>
        <button class="ghost-button" @click="showApplyModal = false">取消</button>
        <button form="apply-form" class="primary-button">提交流程</button>
      </template>
    </ModalDialog>

    <!-- 审批任务 Modal -->
    <ModalDialog v-model="showApproveModal" :title="approveForm.approved ? '同意申请' : '拒绝申请'" width="450px">
      <form id="approve-form" class="form-grid" style="padding: 0" @submit.prevent="submitApprove">
        <p v-if="approveForm.approved" style="color: #4b5563; font-size: 0.95rem; margin-bottom: 10px;">您确认同意该请假申请吗？可以选填审批意见。</p>
        <p v-else style="color: #ef4444; font-size: 0.95rem; margin-bottom: 10px;">您确认拒绝该请假申请吗？建议填写拒绝原因。</p>
        <label>审批意见<textarea v-model="approveForm.comment" rows="3" placeholder="请输入审批意见(选填)..." /></label>
      </form>
      <template #footer>
        <button class="ghost-button" @click="showApproveModal = false">取消</button>
        <button form="approve-form" :class="approveForm.approved ? 'primary-button' : 'danger-button'">确认提交</button>
      </template>
    </ModalDialog>

    <!-- 审批记录 Modal -->
    <ModalDialog v-model="showHistoryModal" title="审批流转记录" width="600px">
      <div v-if="histories.length === 0" style="text-align: center; color: #6b7280; padding: 20px;">
        暂无审批记录
      </div>
      <div v-else class="timeline">
        <div class="timeline-item" v-for="(h, idx) in histories" :key="idx">
          <div class="timeline-dot"></div>
          <div class="timeline-content">
            <div class="timeline-header">
              <h4>{{ h.taskName }}</h4>
              <span class="time">{{ h.endTime ? new Date(h.endTime).toLocaleString() : '审批中...' }}</span>
            </div>
            <p class="assignee">处理人: {{ h.assignee || '暂无' }}</p>
            <div class="comments" v-if="h.comments && h.comments.length > 0">
              <p v-for="(c, cidx) in h.comments" :key="cidx">💬 {{ c }}</p>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <button class="ghost-button" @click="showHistoryModal = false">关闭</button>
      </template>
    </ModalDialog>
  </div>
</template>

<style scoped>
.mb-4 {
  margin-bottom: 24px;
}
.text-success { color: #10b981; font-weight: 500; }
.text-error { color: #ef4444; font-weight: 500; }
.danger-button {
  background: #fef2f2;
  color: #ef4444;
  border: 1px solid #fecaca;
  padding: 8px 16px;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s;
}
.danger-button:hover { background: #fee2e2; }
.table-actions .danger-button {
  padding: 4px 12px;
}

/* 简单的历史记录时间轴样式 */
.timeline {
  position: relative;
  padding-left: 20px;
  margin: 10px 0;
}
.timeline::before {
  content: '';
  position: absolute;
  left: 5px;
  top: 5px;
  bottom: 5px;
  width: 2px;
  background: #e5e7eb;
}
.timeline-item {
  position: relative;
  margin-bottom: 24px;
}
.timeline-item:last-child {
  margin-bottom: 0;
}
.timeline-dot {
  position: absolute;
  left: -20px;
  top: 4px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #3b82f6;
  border: 2px solid #fff;
}
.timeline-content {
  background: #f9fafb;
  border-radius: 6px;
  padding: 12px 16px;
  border: 1px solid #e5e7eb;
}
.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}
.timeline-header h4 {
  margin: 0;
  font-size: 0.95rem;
  color: #111827;
}
.time {
  font-size: 0.85rem;
  color: #6b7280;
}
.assignee {
  margin: 0 0 6px 0;
  font-size: 0.9rem;
  color: #4b5563;
}
.comments {
  background: #fff;
  padding: 8px 12px;
  border-radius: 4px;
  border-left: 3px solid #3b82f6;
  margin: 0;
}
.comments p {
  margin: 0;
  font-size: 0.85rem;
  color: #374151;
}
</style>
