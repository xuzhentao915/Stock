import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useSettingsStore = defineStore('settings', () => {
  // 基础设置
  const language = ref('zh-CN')
  const refreshInterval = ref(30)
  const autoRefresh = ref(true)

  // API配置
  const apiKey = ref('')
  const apiBaseUrl = ref('https://api.siliconflow.cn')
  const modelType = ref('deepseek-r1')

  // 通知设置
  const enableEmail = ref(false)
  const emailAddress = ref('')
  const riskThreshold = ref(5.0) // 风险预警阈值 %
  const enableBrowserNotify = ref(true)

  // Actions
  const saveSettings = () => {
    // 这里可以添加持久化逻辑，例如保存到 localStorage 或调用后端 API
    localStorage.setItem('stock-settings', JSON.stringify({
      language: language.value,
      refreshInterval: refreshInterval.value,
      autoRefresh: autoRefresh.value,
      apiKey: apiKey.value,
      apiBaseUrl: apiBaseUrl.value,
      modelType: modelType.value,
      enableEmail: enableEmail.value,
      emailAddress: emailAddress.value,
      riskThreshold: riskThreshold.value,
      enableBrowserNotify: enableBrowserNotify.value
    }))
    return Promise.resolve(true)
  }

  const loadSettings = () => {
    const saved = localStorage.getItem('stock-settings')
    if (saved) {
      const parsed = JSON.parse(saved)
      language.value = parsed.language || 'zh-CN'
      refreshInterval.value = parsed.refreshInterval || 30
      autoRefresh.value = parsed.autoRefresh !== undefined ? parsed.autoRefresh : true
      apiKey.value = parsed.apiKey || ''
      apiBaseUrl.value = parsed.apiBaseUrl || 'https://api.siliconflow.cn'
      modelType.value = parsed.modelType || 'deepseek-r1'
      enableEmail.value = parsed.enableEmail || false
      emailAddress.value = parsed.emailAddress || ''
      riskThreshold.value = parsed.riskThreshold || 5.0
      enableBrowserNotify.value = parsed.enableBrowserNotify !== undefined ? parsed.enableBrowserNotify : true
    }
  }

  // 初始化加载
  loadSettings()

  return {
    language,
    refreshInterval,
    autoRefresh,
    apiKey,
    apiBaseUrl,
    modelType,
    enableEmail,
    emailAddress,
    riskThreshold,
    enableBrowserNotify,
    saveSettings,
    loadSettings
  }
})
