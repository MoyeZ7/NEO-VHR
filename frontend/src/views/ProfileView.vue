<script setup lang="ts">
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
</script>

<template>
  <div class="page-stack">
    <section class="panel profile-card">
      <header class="panel-heading">
        <div>
          <span>Personal Center</span>
          <h1>个人中心</h1>
        </div>
      </header>
      
      <div class="profile-content">
        <div class="avatar-section">
          <div class="avatar-large">{{ auth.user?.nickname?.charAt(0) || 'U' }}</div>
          <h2>{{ auth.user?.nickname }}</h2>
          <p class="role-badge" v-for="role in auth.user?.roles" :key="role">{{ role }}</p>
        </div>
        
        <div class="info-section">
          <div class="info-group">
            <h3>基本信息</h3>
            <div class="info-list">
              <div class="info-item">
                <span class="label">用户名：</span>
                <span class="value">{{ auth.user?.username }}</span>
              </div>
              <div class="info-item">
                <span class="label">用户 ID：</span>
                <span class="value">{{ auth.user?.userId }}</span>
              </div>
              <div class="info-item">
                <span class="label">所属部门 ID：</span>
                <span class="value">{{ auth.user?.deptId || '未分配' }}</span>
              </div>
            </div>
          </div>

          <div class="info-group">
            <h3>权限信息</h3>
            <div class="perms-list">
              <span class="perm-tag" v-for="perm in auth.user?.permissions" :key="perm">{{ perm }}</span>
              <span class="perm-tag empty" v-if="!auth.user?.permissions?.length">无特殊权限</span>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.profile-card {
  max-width: 800px;
  margin: 0 auto;
}
.profile-content {
  display: flex;
  gap: 40px;
  padding: 20px 0;
}
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 200px;
  border-right: 1px solid #e5e7eb;
  padding-right: 40px;
}
.avatar-large {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: linear-gradient(135deg, #3b82f6, #8b5cf6);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.5rem;
  font-weight: bold;
  margin-bottom: 16px;
  box-shadow: 0 4px 10px rgba(59, 130, 246, 0.3);
}
.avatar-section h2 {
  margin: 0 0 8px 0;
  font-size: 1.25rem;
  color: #111827;
}
.role-badge {
  background: #f3f4f6;
  color: #4b5563;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 0.85rem;
  margin: 4px 0;
}
.info-section {
  flex: 1;
}
.info-group {
  margin-bottom: 30px;
}
.info-group h3 {
  font-size: 1rem;
  color: #374151;
  border-bottom: 2px solid #f3f4f6;
  padding-bottom: 8px;
  margin-bottom: 16px;
}
.info-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.info-item {
  display: flex;
}
.info-item .label {
  width: 120px;
  color: #6b7280;
  font-size: 0.95rem;
}
.info-item .value {
  color: #111827;
  font-weight: 500;
  font-size: 0.95rem;
}
.perms-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.perm-tag {
  background: #ecfdf5;
  color: #059669;
  border: 1px solid #a7f3d0;
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 0.85rem;
  font-family: monospace;
}
.perm-tag.empty {
  background: #f9fafb;
  color: #9ca3af;
  border-color: #e5e7eb;
}
</style>