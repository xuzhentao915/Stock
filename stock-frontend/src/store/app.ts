import { defineStore } from 'pinia'

export const useAppStore = defineStore('app', {
  state: () => ({
    // 主题模式: light, dark
    theme: 'light',
    // 侧边栏展开状态
    sidebarOpened: true,
    // 加载状态
    loading: false,
    // 当前选中的股票代码
    currentStockCode: ''
  }),
  
  getters: {
    isDarkTheme: (state) => state.theme === 'dark',
    isSidebarOpened: (state) => state.sidebarOpened
  },
  
  actions: {
    // 切换主题
    toggleTheme() {
      this.theme = this.theme === 'light' ? 'dark' : 'light'
      document.documentElement.className = this.theme
    },

    // 设置主题
    setTheme(theme: string) {
      this.theme = theme
      document.documentElement.className = theme
    },
    
    // 切换侧边栏
    toggleSidebar() {
      this.sidebarOpened = !this.sidebarOpened
    },
    
    // 设置加载状态
    setLoading(loading: boolean) {
      this.loading = loading
    },
    
    // 设置当前选中的股票代码
    setCurrentStockCode(code: string) {
      this.currentStockCode = code
    }
  }
})