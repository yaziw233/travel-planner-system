
<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAccountStore } from '../stores/account'

const account = useAccountStore()

const route = useRoute()

const pageTitle = computed(() => {
  return String(route.meta.title || '工作台')
})
</script>

<template>
  <header class="app-header">
    <div class="header-left">
      <span class="breadcrumb">旅游管理</span>
      <span class="separator">/</span>
      <strong>{{ pageTitle }}</strong>
    </div>

    <div class="header-right">
      <span class="welcome-text">欢迎使用旅途同行</span>
      <RouterLink to="/app/profile" aria-label="打开个人信息" title="个人信息">
        <el-avatar :size="34" style="background-color: #316d81">
          {{ (account.profile?.nickname || account.profile?.username || '我').slice(0, 1) }}
        </el-avatar>
      </RouterLink>
    </div>
  </header>
</template>

<style scoped>
.app-header {
  height: 64px;
  background: #ffffff;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
}

.breadcrumb,
.separator {
  color: #909399;
}

.header-left strong {
  color: #303133;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.welcome-text {
  color: #606266;
  font-size: 13px;
}
</style>
