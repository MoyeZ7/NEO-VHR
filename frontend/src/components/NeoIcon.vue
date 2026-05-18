<script setup lang="ts">
import {
  Badge,
  CalendarCheck,
  ChevronRight,
  GitBranch,
  LayoutDashboard,
  LogOut,
  Menu,
  Network,
  Search,
  Settings,
  UserRoundSearch,
  Users
} from 'lucide-vue-next'
import type { Component } from 'vue'

defineProps<{ name?: string; size?: number }>()

const icons: Record<string, Component> = {
  Badge,
  CalendarCheck,
  ChevronRight,
  GitBranch,
  LayoutDashboard,
  LogOut,
  Menu,
  Network,
  Search,
  Settings,
  UserRoundSearch,
  Users
}
</script>

<template>
  <component :is="icons[name || 'ChevronRight'] || ChevronRight" :size="size || 18" stroke-width="1.8" />
</template>
