<script setup lang="ts">
import { computed } from 'vue'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const stats = computed(() => [
  { label: '动态菜单', value: auth.menus.length, caption: '由后端 RBAC 返回' },
  { label: '权限点', value: auth.permissions.length, caption: '支持 @PreAuthorize' },
  { label: '当前角色', value: auth.user?.roles.join(', ') || '-', caption: 'JWT 携带数据范围' }
])
</script>

<template>
  <div class="page-stack">
    <header class="page-heading">
      <span>Dashboard</span>
      <h1>早上好，{{ auth.user?.nickname }}</h1>
      <p>这里汇总 Neo VHR 的安全体系、人事主数据和流程中心状态。</p>
    </header>

    <section class="metric-grid">
      <article v-for="stat in stats" :key="stat.label" class="metric-card">
        <span>{{ stat.label }}</span>
        <strong>{{ stat.value }}</strong>
        <p>{{ stat.caption }}</p>
      </article>
    </section>

    <section class="dark-band">
      <div>
        <span>Architecture</span>
        <h2>Spring Boot 3 + Vue 3 + MyBatis-Plus</h2>
      </div>
      <p>后端以 JWT 无状态认证作为入口，菜单与权限随登录态返回；前端在路由守卫中按菜单动态注册页面。</p>
    </section>
  </div>
</template>
