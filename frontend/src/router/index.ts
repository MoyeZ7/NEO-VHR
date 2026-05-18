import type { Component } from 'vue'
import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import NeoShell from '@/layout/NeoShell.vue'
import LoginView from '@/views/LoginView.vue'
import DashboardView from '@/views/DashboardView.vue'
import ProfileView from '@/views/ProfileView.vue'
import DeptView from '@/views/DeptView.vue'
import PositionView from '@/views/PositionView.vue'
import EmployeeView from '@/views/EmployeeView.vue'
import TransferView from '@/views/TransferView.vue'
import SalaryAdjustView from '@/views/SalaryAdjustView.vue'
import SalaryAccountView from '@/views/SalaryAccountView.vue'
import EmpAccountView from '@/views/EmpAccountView.vue'
import MonthEndView from '@/views/MonthEndView.vue'
import SalaryTableView from '@/views/SalaryTableView.vue'
import SalaryQueryView from '@/views/SalaryQueryView.vue'
import StatGeneralView from '@/views/StatGeneralView.vue'
import StatPointsView from '@/views/StatPointsView.vue'
import StatHrView from '@/views/StatHrView.vue'
import StatRecordView from '@/views/StatRecordView.vue'
import LeaveView from '@/views/LeaveView.vue'
import EmptyView from '@/views/EmptyView.vue'
import { useAuthStore } from '@/stores/auth'
import type { MenuNode } from '@/types'

const componentMap: Record<string, Component> = {
  DashboardView,
  DeptView,
  PositionView,
  EmployeeView,
  TransferView,
  SalaryAdjustView,
  SalaryAccountView,
  EmpAccountView,
  MonthEndView,
  SalaryTableView,
  SalaryQueryView,
  StatGeneralView,
  StatPointsView,
  StatHrView,
  StatRecordView,
  LeaveView,
  RewardView: EmptyView,
  TrainingView: EmptyView
}

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', name: 'Login', component: LoginView },
    {
      path: '/',
      name: 'NeoShell',
      component: NeoShell,
      redirect: '/dashboard',
      children: [
        { path: 'dashboard', name: 'Dashboard', component: DashboardView },
        { path: 'profile', name: 'Profile', component: ProfileView }
      ]
    },
    { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
  ]
})

export function registerDynamicRoutes(menus: MenuNode[]) {
  const routeMenus = flattenMenus(menus).filter((menu) => menu.menuType === 'C' && componentMap[menu.component])
  routeMenus.forEach((menu) => {
    const routeName = `Dynamic${menu.menuId}`
    if (router.hasRoute(routeName)) return
    router.addRoute('NeoShell', {
      path: menu.path.replace(/^\//, ''),
      name: routeName,
      component: componentMap[menu.component],
      meta: { title: menu.menuName, icon: menu.icon }
    })
  })
}

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (to.path === '/login') {
    return true
  }
  if (!auth.token) {
    return '/login'
  }
  if (!auth.ready) {
    await auth.bootstrap()
    registerDynamicRoutes(auth.menus)
    return to.fullPath
  }
  return true
})

function flattenMenus(menus: MenuNode[]): MenuNode[] {
  return menus.flatMap((menu) => [menu, ...flattenMenus(menu.children || [])])
}

export default router
