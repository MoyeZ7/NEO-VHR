<script setup lang="ts">
import { useRoute } from 'vue-router'
const route = useRoute()
</script>

<template>
  <div class="page-stack">
    <section class="panel">
      <header class="panel-heading">
        <div>
          <span>Building...</span>
          <h1>{{ route.meta.title || '敬请期待' }}</h1>
        </div>
      </header>
      <div style="padding: 60px 0; text-align: center; color: #6b7280;">
        <div style="font-size: 48px; margin-bottom: 16px;">🚧</div>
        <p>该功能模块正在开发中，敬请期待！</p>
        <p style="font-size: 0.85rem; color: #9ca3af; margin-top: 8px;">路径: {{ route.path }}</p>
      </div>
    </section>
  </div>
</template>
