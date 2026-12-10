
<script setup lang="ts">
import AppSidebar from '../components/AppSidebar.vue'
import AppHeader from '../components/AppHeader.vue'
</script>

<template>
  <div class="app-layout">

    <!-- 左侧导航 -->
    <aside class="sidebar-container">
      <AppSidebar />
    </aside>

    <!-- 右侧主体 -->
    <div class="main-container">

      <!-- 顶部导航 -->
      <header class="header-container">
        <AppHeader />
      </header>

      <!-- 页面内容 -->
      <main class="main-content">
        <RouterView />
      </main>

    </div>
  </div>
</template>

<style scoped>

.app-layout {
  display: flex;
  width: 100%;
  height: 100vh;
  overflow: hidden;
  background: #f5f7fa;
}

.main-container {
  flex: 1;
  min-width: 0;
  height: 100vh;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.main-content {
  flex: 1;
  min-height: 0;
  padding: 28px;
  overflow-y: auto;
  overflow-x: hidden;
  overscroll-behavior: contain;
}

/* 美化内容区滚动条 */
.main-content::-webkit-scrollbar {
  width: 7px;
}

.main-content::-webkit-scrollbar-thumb {
  background: #d5dfeb;
  border-radius: 10px;
}

.main-content::-webkit-scrollbar-thumb:hover {
  background: #aebfd4;
}


@media (max-width: 768px) {
  .sidebar-container {
    width: 72px;
    min-width: 72px;
  }

  .main-content {
    padding: 16px;
  }
}
</style>


