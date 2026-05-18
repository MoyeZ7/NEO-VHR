<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { registerDynamicRoutes } from '@/router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()
const username = ref('admin')
const password = ref('admin123')
const loading = ref(false)
const error = ref('')

async function submit() {
  loading.value = true
  error.value = ''
  try {
    await auth.login(username.value, password.value)
    registerDynamicRoutes(auth.menus)
    router.replace('/dashboard')
  } catch (err) {
    error.value = err instanceof Error ? err.message : '登录失败'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="login-page">
    <section class="login-hero">
      <div class="hero-copy">
        <span>Neo VHR</span>
        <h1>企业组织与流程<br />一体化工作台。</h1>
        <p style="margin-top: 24px; color: #a1a1aa; font-size: 1.1rem; line-height: 1.6;">
          提供员工档案、薪资结算、工作流审批及全局数据驾驶舱，致力于打造现代化的人力资源管理体验。
        </p>
      </div>
      <form class="login-panel" @submit.prevent="submit">
        <h2>登录</h2>
        <label>
          账号
          <input v-model="username" autocomplete="username" placeholder="请输入您的员工账号" />
        </label>
        <label>
          密码
          <input v-model="password" type="password" autocomplete="current-password" placeholder="请输入登录密码" />
        </label>
        <p v-if="error" class="form-error">{{ error }}</p>
        <button class="primary-button" style="margin-top: 10px;" :disabled="loading">{{ loading ? '正在验证身份...' : '进入系统' }}</button>
      </form>
    </section>
  </main>
</template>
