import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/dashboard/index.vue'),
    meta: {
      title: '仪表盘'
    }
  },
  {
    path: '/stock-data',
    name: 'StockData',
    component: () => import('../views/stock-data/index.vue'),
    meta: {
      title: '股票数据'
    }
  },
  {
    path: '/ai-analysis',
    name: 'AIAnalysis',
    component: () => import('../views/ai-analysis/index.vue'),
    meta: {
      title: 'AI分析'
    }
  },
  {
    path: '/model-mgmt',
    name: 'ModelMgmt',
    component: () => import('../views/model-mgmt/index.vue'),
    meta: {
      title: '模型管理'
    }
  },
  {
    path: '/system-setting',
    name: 'SystemSetting',
    component: () => import('../views/system-setting/index.vue'),
    meta: {
      title: '系统设置'
    }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由前置守卫
router.beforeEach((to, _from, next) => {
  // 设置页面标题
  document.title = `${to.meta.title || 'AI智能股票分析系统'} - 股票分析系统`
  next()
})

export default router