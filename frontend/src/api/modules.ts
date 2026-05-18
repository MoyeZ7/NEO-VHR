import { request, type ApiResponse } from './request'
import type { DeptNode, Employee, EmployeeQuery, EmployeeView, LoginPayload, LoginResult, MenuNode, Position, LeaveRecord, LeaveTask } from '@/types'

const unwrap = <T>(promise: Promise<{ data: ApiResponse<T> }>) => promise.then((res) => res.data.data)

export const authApi = {
  login: (payload: LoginPayload) => unwrap<LoginResult>(request.post('/auth/login', payload)),
  me: () => unwrap<LoginResult>(request.get('/auth/me'))
}

export const deptApi = {
  tree: () => unwrap<DeptNode[]>(request.get('/system/depts/tree')),
  create: (payload: Partial<DeptNode>) => unwrap<DeptNode>(request.post('/system/depts', payload)),
  update: (deptId: number, payload: Partial<DeptNode>) => unwrap<DeptNode>(request.put(`/system/depts/${deptId}`, payload)),
  remove: (deptId: number) => unwrap<void>(request.delete(`/system/depts/${deptId}`))
}

export const positionApi = {
  list: () => unwrap<Position[]>(request.get('/system/positions')),
  create: (payload: Partial<Position>) => unwrap<Position>(request.post('/system/positions', payload)),
  update: (positionId: number, payload: Partial<Position>) => unwrap<Position>(request.put(`/system/positions/${positionId}`, payload)),
  remove: (positionId: number) => unwrap<void>(request.delete(`/system/positions/${positionId}`))
}

export const employeeApi = {
  page: (params: EmployeeQuery) => unwrap<{ total: number; records: EmployeeView[] }>(request.get('/hr/employees', { params })),
  create: (payload: Partial<Employee>) => unwrap<Employee>(request.post('/hr/employees', payload)),
  update: (employeeId: number, payload: Partial<Employee>) => unwrap<Employee>(request.put(`/hr/employees/${employeeId}`, payload)),
  remove: (employeeId: number) => unwrap<void>(request.delete(`/hr/employees/${employeeId}`)),
  import: (file: File) => {
    const form = new FormData()
    form.append('file', file)
    return unwrap<number>(request.post('/hr/employees/import', form))
  },
  export: (query: EmployeeQuery) => request.get('/hr/employees/export', { params: query, responseType: 'blob' })
}

export const leaveApi = {
  mine: () => unwrap<LeaveRecord[]>(request.get('/workflow/leaves/mine')),
  submit: (payload: { startDate: string; endDate: string; reason: string }) => unwrap<LeaveRecord>(request.post('/workflow/leaves', payload)),
  tasks: () => unwrap<LeaveTask[]>(request.get('/workflow/leaves/tasks')),
  approve: (taskId: string, approved: boolean, comment?: string) => unwrap<void>(request.post(`/workflow/leaves/tasks/${taskId}/approve`, null, { params: { approved, comment } })),
  history: (processInstanceId: string) => unwrap<any[]>(request.get(`/workflow/leaves/history/${processInstanceId}`))
}

export const salarySuitApi = {
  list: () => unwrap<SalarySuit[]>(request.get('/salary/suits')),
  create: (payload: Partial<SalarySuit>) => unwrap<SalarySuit>(request.post('/salary/suits', payload)),
  update: (suitId: number, payload: Partial<SalarySuit>) => unwrap<SalarySuit>(request.put(`/salary/suits/${suitId}`, payload)),
  remove: (suitId: number) => unwrap<void>(request.delete(`/salary/suits/${suitId}`))
}

export const salaryEmpSuitApi = {
  list: () => unwrap<SalaryEmpSuit[]>(request.get('/salary/emp-suits')),
  save: (payload: Partial<SalaryEmpSuit>) => unwrap<SalaryEmpSuit>(request.post('/salary/emp-suits', payload))
}

export const salaryRecordApi = {
  list: (year: number, month: number) => unwrap<SalaryRecord[]>(request.get('/salary/records', { params: { year, month } })),
  generate: (year: number, month: number) => unwrap<void>(request.post('/salary/records/generate', null, { params: { year, month } })),
  updateStatus: (year: number, month: number, oldStatus: number, newStatus: number) => unwrap<void>(request.post('/salary/records/status', null, { params: { year, month, oldStatus, newStatus } })),
  updateDraft: (recordId: number, payload: Partial<SalaryRecord>) => unwrap<SalaryRecord>(request.put(`/salary/records/${recordId}`, payload))
}

export const salaryAdjustApi = {
  list: () => unwrap<any[]>(request.get('/hr/salary-adjust')),
  submit: (payload: any) => unwrap<any>(request.post('/hr/salary-adjust', payload)),
  approve: (adjustId: number, approved: boolean) => unwrap<void>(request.post(`/hr/salary-adjust/${adjustId}/approve`, null, { params: { approved } }))
}

export const statApi = {
  general: () => unwrap<any>(request.get('/statistics/general')),
  points: () => unwrap<any>(request.get('/statistics/points')),
  hr: () => unwrap<any>(request.get('/statistics/hr')),
  records: () => unwrap<any>(request.get('/statistics/records'))
}
