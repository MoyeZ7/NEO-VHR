export interface LoginPayload {
  username: string
  password: string
}

export interface LoginResult {
  token: string | null
  user: LoginUser
  menus: MenuNode[]
}

export interface LoginUser {
  userId: number
  deptId: number
  username: string
  nickname: string
  roles: string[]
  permissions: string[]
}

export interface MenuNode {
  menuId: number
  parentId: number
  menuName: string
  menuType: 'M' | 'C' | 'F'
  path: string
  component: string
  icon: string
  perms?: string
  sort: number
  children: MenuNode[]
}

export interface DeptNode {
  deptId: number
  parentId: number
  ancestors: string
  deptName: string
  sort: number
  leader: string
  status: number
  children: DeptNode[]
}

export interface Position {
  positionId: number
  positionCode: string
  positionName: string
  sort: number
  status: number
}

export interface Employee {
  employeeId: number
  userId?: number
  deptId: number
  positionId: number
  employeeNo: string
  name: string
  gender: string
  phone: string
  email: string
  hireDate: string
  employmentStatus: string
  baseSalary: number
}

export interface EmployeeView extends Employee {
  deptName: string
  positionName: string
}

export interface EmployeeQuery {
  keyword?: string
  deptId?: number | ''
  positionId?: number | ''
  employmentStatus?: string
  page?: number
  size?: number
}

export interface LeaveRecord {
  leaveId: number
  userId: number
  startDate: string
  endDate: string
  reason: string
  approvalStatus: string
  processInstanceId: string
}

export interface LeaveTask {
  taskId: string
  taskName: string
  createTime: string
  leave: LeaveRecord
}

export interface LeaveHistory {
  taskName: string
  assignee: string
  endTime: string | null
  comments: string[]
}

export interface SalaryAdjust {
  adjustId: number
  employeeId: number
  oldSalary: number
  newSalary: number
  reason: string
  approvalStatus: string
  createTime: string
}

export interface SalarySuit {
  suitId: number
  suitName: string
  transportAllowance: number
  foodAllowance: number
  medicalBase: number
  medicalRatio: number
  pensionBase: number
  pensionRatio: number
}

export interface SalaryEmpSuit {
  employeeId: number
  suitId: number
  createTime?: string
  updateTime?: string
}

export interface SalaryRecord {
  recordId: number
  employeeId: number
  periodYear: number
  periodMonth: number
  baseSalary: number
  allowance: number
  bonus: number
  deduction: number
  socialSecurity: number
  tax: number
  netSalary: number
  status: number
  createTime?: string
}
