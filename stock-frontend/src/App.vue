<script setup lang="ts">
import { ref, computed } from 'vue'
import { useAppStore } from './store/app'
import { useRouter } from 'vue-router'

const appStore = useAppStore()
const router = useRouter()
const isCollapse = ref(false)

// 导航菜单
const menuItems = [
  { path: '/dashboard', icon: 'Odometer', title: '仪表盘', iconBg: '#ECF5FF' },
  { path: '/stock-data', icon: 'DocumentCopy', title: '股票数据', iconBg: '#F0F9EB' },
  { path: '/ai-analysis', icon: 'Cpu', title: 'AI分析', iconBg: '#FEFCE8' },
  { path: '/model-mgmt', icon: 'Connection', title: '模型管理', iconBg: '#FEF0F0' },
  { path: '/system-setting', icon: 'Setting', title: '系统设置', iconBg: '#F5F7FA' }
]

// 当前激活的菜单
const activeMenu = computed(() => {
  return router.currentRoute.value.path || '/dashboard'
})
</script>

<template>
  <div class="app-container">
    <!-- 侧边栏 -->
    <el-aside
      :width="isCollapse ? '80px' : '240px'"
      class="app-sidebar"
      :class="{ 'is-collapse': isCollapse }"
    >
      <div class="sidebar-logo">
        <div class="logo-icon">
          <el-icon class="logo-main-icon" :size="28" color="white"><TrendCharts /></el-icon>
        </div>
        <transition name="fade">
          <span v-if="!isCollapse" class="logo-text">StockAI</span>
        </transition>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        router
        :collapse="isCollapse"
        background-color="transparent"
        text-color="var(--text-primary)"
        active-text-color="var(--primary-color)"
      >
        <el-menu-item
          v-for="item in menuItems"
          :key="item.path"
          :index="item.path"
          class="menu-item"
        >
          <el-icon class="menu-icon-wrapper" :style="{ backgroundColor: isCollapse ? 'transparent' : item.iconBg }">
            <component :is="item.icon" :style="{ color: item.path === activeMenu ? 'var(--primary-color)' : 'var(--text-regular)' }" />
          </el-icon>
          <template #title>
            <span class="menu-title">{{ item.title }}</span>
          </template>
        </el-menu-item>
      </el-menu>
      
      <!-- 侧边栏底部信息 -->
      <div v-if="!isCollapse" class="sidebar-footer">
        <div class="version-info">
          <span class="version-label">版本</span>
          <span class="version-number">v1.0.0</span>
        </div>
      </div>
    </el-aside>
    
    <!-- 主内容区域 -->
    <el-container class="app-main">
      <!-- 顶部导航栏 -->
      <el-header class="app-header">
        <div class="header-left">
          <el-button
            @click="isCollapse = !isCollapse"
            type="text"
            class="collapse-btn"
          >
            <el-icon :size="24"><component :is="isCollapse ? 'Expand' : 'Fold'" /></el-icon>
          </el-button>
          <div class="header-breadcrumb">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item>{{ $route.meta.title || 'AI智能股票分析系统' }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
        </div>
        
        <div class="header-right">
          <!-- 通知中心 -->
          <el-button
            type="text"
            class="header-btn notification-btn"
          >
            <el-badge :value="3" class="notification-badge">
              <el-icon :size="20"><Bell /></el-icon>
            </el-badge>
          </el-button>
          
          <!-- 主题切换 -->
          <el-button
            type="text"
            class="header-btn"
          >
             <el-icon :size="20"><component :is="appStore.isDarkTheme ? 'Sunny' : 'Moon'" /></el-icon>
          </el-button>
          
          <!-- 用户信息 -->
          <el-dropdown class="user-dropdown" trigger="click">
            <div class="user-info">
              <el-avatar :size="32" class="user-avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span v-if="!isCollapse" class="user-name">管理员</span>
              <el-icon class="el-icon--right"><CaretBottom /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu class="user-dropdown-menu">
                <el-dropdown-item>
                  <el-icon><User /></el-icon>
                  <span>个人中心</span>
                </el-dropdown-item>
                <el-dropdown-item>
                  <el-icon><Setting /></el-icon>
                  <span>设置</span>
                </el-dropdown-item>
                <el-dropdown-item divided>
                  <el-icon><SwitchButton /></el-icon>
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 内容区域 -->
      <el-main class="app-content">
        <div class="content-wrapper">
          <router-view />
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<style scoped>
/* 应用容器 */
.app-container {
  display: flex;
  height: 100vh;
  overflow: hidden;
  background-color: var(--background-light);
}

/* 侧边栏样式 */
.app-sidebar {
  background-color: var(--background-white);
  box-shadow: 2px 0 12px rgba(0, 0, 0, 0.05);
  transition: all var(--transition-base);
  z-index: 100;
  border-radius: 0 var(--border-radius-md) var(--border-radius-md) 0;
  display: flex;
  flex-direction: column;
}

/* 侧边栏折叠状态 */
.app-sidebar.is-collapse {
  box-shadow: 1px 0 8px rgba(0, 0, 0, 0.05);
}

/* 侧边栏Logo */
.sidebar-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px 0;
  margin-bottom: 20px;
}

.logo-icon {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, var(--primary-color), var(--primary-dark));
  border-radius: var(--border-radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-md);
}

.logo-main-icon {
  font-size: 28px;
  color: white;
}

.logo-text {
  margin-left: 12px;
  font-size: 20px;
  font-weight: 700;
  color: var(--primary-color);
  background: linear-gradient(135deg, var(--primary-color), var(--primary-dark));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* 侧边栏菜单 */
.sidebar-menu {
  border-right: none;
  flex: 1;
  padding: 0 12px;
}

.menu-item {
  margin-bottom: 8px;
  border-radius: var(--border-radius-sm);
  overflow: hidden;
  transition: all var(--transition-base);
  height: 50px;
  line-height: 50px;
  display: flex;
  align-items: center;
}

.menu-item:hover {
  background-color: var(--background-light) !important;
  transform: translateX(4px);
}

.menu-item.is-active {
  background-color: var(--primary-light) !important;
  position: relative;
}

.menu-item.is-active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 10%;
  height: 80%;
  width: 4px;
  background-color: var(--primary-color);
  border-radius: 0 4px 4px 0;
}

/* 菜单图标包装 */
.menu-icon-wrapper {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-base);
  margin-right: 12px;
  font-size: 18px;
}

.menu-title {
  font-weight: 500;
}

.menu-item.is-active .menu-icon-wrapper {
  background-color: white !important;
  box-shadow: var(--shadow-sm);
}

/* 侧边栏底部 */
.sidebar-footer {
  padding: 20px;
  border-top: 1px solid var(--border-color);
  margin-top: auto;
  background-color: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(10px);
}

.version-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.version-label {
  font-size: 12px;
  color: var(--text-secondary);
}

.version-number {
  font-size: 13px;
  font-weight: 600;
  color: var(--primary-color);
  background: var(--primary-light);
  padding: 2px 8px;
  border-radius: 10px;
}

/* 主内容区域 */
.app-main {
  display: flex;
  flex-direction: column;
  flex: 1;
  overflow: hidden;
  background-color: var(--background-light);
}

/* 顶部导航栏 */
.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background-color: var(--background-white);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.03);
  z-index: 99;
  height: 64px;
  margin: 16px 24px 0 24px;
  border-radius: var(--border-radius-md);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  color: var(--text-primary);
  transition: all var(--transition-base);
  padding: 8px;
  border-radius: 8px;
}

.collapse-btn:hover {
  color: var(--primary-color);
  background-color: var(--primary-light);
}

.header-breadcrumb {
  font-size: 14px;
  margin-left: 8px;
}

.header-breadcrumb .el-breadcrumb__inner {
  color: var(--text-secondary);
  font-weight: 400;
}

.header-breadcrumb .el-breadcrumb__item:last-child .el-breadcrumb__inner {
  color: var(--text-primary);
  font-weight: 600;
}

.header-breadcrumb .el-breadcrumb__separator {
  color: var(--text-placeholder);
  margin: 0 8px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-btn {
  color: var(--text-regular);
  transition: all var(--transition-base);
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-btn:hover {
  color: var(--primary-color);
  background-color: var(--background-light);
}

.notification-btn {
  margin-right: 4px;
}

.notification-badge {
  display: flex;
  align-items: center;
}

.notification-badge :deep(.el-badge__content) {
  border: 2px solid white;
}

/* 用户信息 */
.user-dropdown {
  cursor: pointer;
  margin-left: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  transition: all var(--transition-base);
  padding: 4px 8px 4px 4px;
  border-radius: 20px;
  border: 1px solid transparent;
}

.user-info:hover {
  background-color: var(--background-light);
  border-color: var(--border-color);
}

.user-avatar {
  background: linear-gradient(135deg, var(--primary-color), var(--primary-light));
  color: white;
  border: 2px solid white;
  box-shadow: var(--shadow-sm);
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 内容区域 */
.app-content {
  padding: 24px;
  overflow-y: auto;
  background-color: var(--background-light);
}

.content-wrapper {
  width: 100%;
  min-height: 100%;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .app-header {
    padding: 0 20px;
  }
  
  .app-content {
    padding: 20px;
  }
}

@media (max-width: 768px) {
  .app-sidebar {
    position: absolute;
    left: 0;
    top: 0;
    height: 100%;
    z-index: 1000;
  }
  
  .app-header {
    padding: 0 16px;
  }
  
  .app-header .header-breadcrumb {
    display: none;
  }
  
  .app-content {
    padding: 16px;
  }
}
</style>
