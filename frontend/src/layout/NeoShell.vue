<script setup lang="ts">
import { computed, ref } from 'vue'
import { RouterLink, RouterView, useRoute, useRouter } from 'vue-router'
import NeoIcon from '@/components/NeoIcon.vue'
import { useAuthStore } from '@/stores/auth'
import type { MenuNode } from '@/types'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const collapsed = ref(false)

const menuTree = computed(() => auth.menus.filter((menu) => menu.menuType === 'M' || menu.menuType === 'C'))

function visibleChildren(menu: MenuNode) {
  return (menu.children || []).filter((child) => child.menuType === 'C')
}

function logout() {
  auth.logout()
  router.replace('/login')
}
</script>

<template>
  <div class="app-shell" :class="{ collapsed }">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">N</div>
        <div class="brand-copy">
          <strong>Neo VHR</strong>
          <span>People Operations</span>
        </div>
      </div>

      <nav class="side-nav">
        <template v-for="menu in menuTree" :key="menu.menuId">
          <RouterLink v-if="menu.menuType === 'C'" :to="menu.path" class="nav-link" :class="{ active: route.path === menu.path }">
            <NeoIcon :name="menu.icon" />
            <span>{{ menu.menuName }}</span>
          </RouterLink>
          <section v-else class="nav-group">
            <p>{{ menu.menuName }}</p>
            <RouterLink
              v-for="child in visibleChildren(menu)"
              :key="child.menuId"
              :to="child.path"
              class="nav-link"
              :class="{ active: route.path === child.path }"
            >
              <NeoIcon :name="child.icon" />
              <span>{{ child.menuName }}</span>
            </RouterLink>
          </section>
        </template>
      </nav>
    </aside>

    <main class="workspace">
      <header class="topbar">
        <button class="icon-button" title="切换侧栏" @click="collapsed = !collapsed">
          <NeoIcon name="Menu" />
        </button>
        <div class="topbar-title">
          <span>Neo VHR</span>
          <strong>{{ String(route.meta.title || '企业微人事工作台') }}</strong>
        </div>
        <div class="topbar-user">
          <RouterLink to="/profile" class="text-button" style="text-decoration: none;">
            <NeoIcon name="User" :size="16" />
            <span>{{ auth.user?.nickname }}</span>
          </RouterLink>
          <button class="text-button" @click="logout">
            <NeoIcon name="LogOut" :size="16" />
            退出
          </button>
        </div>
      </header>

      <section class="content-surface">
        <RouterView />
      </section>
    </main>
  </div>
</template>
