
<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'

import {
  House,
  Suitcase,
  Compass,
  Star,
  Calendar,
  MapLocation,
  Setting,
  Document,
  User,
  Lock
} from '@element-plus/icons-vue'

import BrandLogo from './BrandLogo.vue'
import request from '../utils/request'

const route = useRoute()

interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

interface UserProfile {
  systemRole: string
}

const isAdmin = ref(false)

// 获取当前登录用户身份
async function loadCurrentUser() {
  try {
    const response = await request.get<ApiResponse<UserProfile>>(
      '/auth/me'
    )

    isAdmin.value =
      response.data.data?.systemRole?.toUpperCase() === 'ADMIN'
  } catch {
    isAdmin.value = false
  }
}

onMounted(() => {
  loadCurrentUser()
})

// 当前菜单高亮
const activeMenu = computed(() => {
  if (route.name === 'admin-users') {
    return '/app/admin/users'
  }

  if (route.name === 'admin-pois') {
    return '/app/admin/pois'
  }

  if (route.name === 'admin-system-settings') {
    return '/app/admin/system-settings'
  }

  if (route.name === 'admin-operation-logs') {
    return '/app/admin/operation-logs'
  }

  if (route.name === 'itinerary') {
    return route.query.view === 'map'
      ? '/app/itinerary?view=map'
      : '/app/itinerary'
  }

  if (route.name === 'favorites') {
    return '/app/favorites'
  }

  if (route.name === 'pois' || route.name === 'poi-detail') {
    return '/app/pois'
  }

  if (route.path.startsWith('/app/trips')) {
    return '/trips'
  }

  return '/dashboard'
})
</script>

<template>
  <aside class="sidebar">

    <!-- 系统 Logo -->
    <div class="brand">
      <BrandLogo />

      <div class="brand-info">
        <h2>旅途同行</h2>
        <span>TRAVEL PLANNER</span>
      </div>
    </div>

    <!-- 导航菜单 -->
    <el-menu
      :default-active="activeMenu"
      router
      class="sidebar-menu"
    >

      <!-- 管理员后台 -->
      <el-sub-menu v-if="isAdmin" index="/app/admin">

        <template #title>
          <el-icon><Setting /></el-icon>
          <span>管理员后台</span>
        </template>

        <el-menu-item index="/app/admin/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>

        <el-menu-item index="/app/admin/pois">
          <el-icon><Compass /></el-icon>
          <span>景点管理</span>
        </el-menu-item>

        <el-menu-item index="/app/admin/system-settings">
          <el-icon><Lock /></el-icon>
          <span>系统权限设置</span>
        </el-menu-item>

        <el-menu-item index="/app/admin/operation-logs">
          <el-icon><Document /></el-icon>
          <span>操作日志</span>
        </el-menu-item>

      </el-sub-menu>

      <!-- 普通用户菜单 -->
      <el-menu-item index="/dashboard">
        <el-icon><House /></el-icon>
        <span>工作台</span>
      </el-menu-item>

      <el-menu-item index="/trips">
        <el-icon><Suitcase /></el-icon>
        <span>我的旅行</span>
      </el-menu-item>

      <el-menu-item index="/app/pois">
        <el-icon><Compass /></el-icon>
        <span>景点发现</span>
      </el-menu-item>

      <el-menu-item index="/app/itinerary">
        <el-icon><Calendar /></el-icon>
        <span>每日行程</span>
      </el-menu-item>

      <el-menu-item index="/app/itinerary?view=map">
        <el-icon><MapLocation /></el-icon>
        <span>行程地图</span>
      </el-menu-item>

      <el-menu-item index="/app/favorites">
        <el-icon><Star /></el-icon>
        <span>我的收藏</span>
      </el-menu-item>

    </el-menu>

    <!-- 底部信息 -->
    <div class="sidebar-footer">
      旅游行程规划与协作管理系统
      <br />
      Version 1.0
    </div>

  </aside>
</template>

<style scoped>
.sidebar {
  width: 100%;
  height: 100%;
  min-height: 100%;
  background: #ffffff;
  border-right: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.brand {
  height: 76px;
  display: flex;
  align-items: center;
  padding: 0 22px;
  gap: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.brand-logo {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  background: #409eff;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: bold;
}

.brand-info h2 {
  font-size: 16px;
  margin: 0 0 4px;
  color: #303133;
}

.brand-info span {
  font-size: 9px;
  color: #909399;
  letter-spacing: 1px;
}

.sidebar-menu {
  border-right: none;
  padding: 18px 10px;
  flex: 1;
  overflow-y: auto;
}

.sidebar-menu :deep(.el-menu-item) {
  height: 48px;
  border-radius: 8px;
  margin-bottom: 8px;
}

.sidebar-footer {
  padding: 20px;
  font-size: 11px;
  line-height: 1.8;
  color: #a0a5ad;
  border-top: 1px solid #f0f0f0;
}
</style>
