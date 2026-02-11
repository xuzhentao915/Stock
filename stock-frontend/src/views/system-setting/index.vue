<script setup lang="ts">
import { ref, computed } from 'vue'
import { useAppStore } from '../../store/app'
import { useSettingsStore } from '../../store/settings'
import { ElMessage } from 'element-plus'

// Store
const appStore = useAppStore()
const settingsStore = useSettingsStore()

// 页面状态
const activeTab = ref('basic')
const loading = ref(false)

// 菜单配置
const menuItems = [
  { key: 'basic', label: '通用设置', icon: 'Operation' },
  { key: 'api', label: 'API 连接', icon: 'Connection' },
  { key: 'notification', label: '通知与预警', icon: 'Bell' },
  { key: 'about', label: '关于 StockAI', icon: 'InfoFilled' }
]

// 选项数据
const languages = [
  { label: '简体中文', value: 'zh-CN' },
  { label: 'English', value: 'en-US' }
]

const refreshOptions = [
  { label: '10s', value: 10 },
  { label: '30s', value: 30 },
  { label: '60s', value: 60 },
  { label: '5m', value: 300 }
]

const modelOptions = [
  { label: 'DeepSeek-R1 (推荐)', value: 'deepseek-r1' },
  { label: 'DeepSeek-V3', value: 'deepseek-v3' },
  { label: 'Qwen-2.5-72B', value: 'qwen-2.5-72b' },
  { label: 'Llama-3.3-70B', value: 'llama-3.3-70b' }
]

// 计算属性
const currentTabLabel = computed(() => menuItems.find(i => i.key === activeTab.value)?.label)

// 保存设置
const handleSave = async () => {
  loading.value = true
  try {
    await settingsStore.saveSettings()
    setTimeout(() => {
      ElMessage.success('配置已保存')
      loading.value = false
    }, 600)
  } catch (error) {
    ElMessage.error('保存失败')
    loading.value = false
  }
}

// 检查更新
const handleCheckUpdate = () => {
  const loadingInstance = ElMessage.info('Checking for updates...')
  setTimeout(() => {
    loadingInstance.close()
    ElMessage.success('You are on the latest version (v1.0.0)')
  }, 1200)
}
</script>

<template>
  <div class="setting-container">
    <div class="unified-settings-card">
      <!-- 左侧边栏 -->
      <div class="settings-sidebar">
        <div class="sidebar-header">
          <div class="sidebar-title">系统设置</div>
        </div>
        
        <div class="menu-list">
          <div 
            v-for="item in menuItems" 
            :key="item.key"
            class="menu-item"
            :class="{ active: activeTab === item.key }"
            @click="activeTab = item.key"
          >
            <el-icon class="menu-icon"><component :is="item.icon" /></el-icon>
            <span class="menu-label">{{ item.label }}</span>
          </div>
        </div>
        
        <div class="sidebar-footer">
          <div class="user-profile">
            <el-avatar :size="32" class="user-avatar">A</el-avatar>
            <div class="user-info">
              <div class="user-name">Admin User</div>
              <div class="user-role">Administrator</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧内容区 -->
      <div class="settings-main">
        <!-- 顶部操作栏 -->
        <div class="main-header">
          <h2 class="section-title">{{ currentTabLabel }}</h2>
          <el-button type="primary" :loading="loading" @click="handleSave" round class="save-btn">
            保存修改
          </el-button>
        </div>

        <!-- 滚动内容区 -->
        <div class="content-scroll-area">
          <transition name="fade-scale" mode="out-in">
            <div :key="activeTab" class="tab-content">
              
              <!-- 基础设置 -->
              <div v-if="activeTab === 'basic'" class="setting-group">
                <div class="group-title">界面与外观</div>
                <div class="setting-item">
                  <div class="item-info">
                    <span class="label">系统语言</span>
                    <span class="desc">选择整个应用程序的显示语言</span>
                  </div>
                  <div class="item-control">
                    <el-select v-model="settingsStore.language" style="width: 140px">
                      <el-option v-for="l in languages" :key="l.value" :label="l.label" :value="l.value" />
                    </el-select>
                  </div>
                </div>
                
                <div class="setting-item">
                  <div class="item-info">
                    <span class="label">外观主题</span>
                    <span class="desc">切换深色/浅色模式以适应环境</span>
                  </div>
                  <div class="item-control">
                    <el-radio-group v-model="appStore.theme" @change="(val: any) => appStore.setTheme(val as string)" size="default">
                      <el-radio-button label="light"><el-icon><Sunny /></el-icon> 浅色</el-radio-button>
                      <el-radio-button label="dark"><el-icon><Moon /></el-icon> 深色</el-radio-button>
                    </el-radio-group>
                  </div>
                </div>
                
                <div class="divider"></div>
                <div class="group-title">数据刷新</div>
                
                <div class="setting-item">
                  <div class="item-info">
                    <span class="label">自动刷新</span>
                    <span class="desc">启用后将定期从服务器获取最新行情</span>
                  </div>
                  <div class="item-control">
                    <el-switch v-model="settingsStore.autoRefresh" />
                  </div>
                </div>
                
                <div class="setting-item" v-if="settingsStore.autoRefresh">
                  <div class="item-info">
                    <span class="label">刷新间隔</span>
                  </div>
                  <div class="item-control">
                    <el-select v-model="settingsStore.refreshInterval" style="width: 140px">
                      <el-option v-for="opt in refreshOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
                    </el-select>
                  </div>
                </div>
              </div>

              <!-- API 配置 -->
              <div v-else-if="activeTab === 'api'" class="setting-group">
                <div class="group-title">LLM 服务配置</div>
                <div class="api-card">
                  <el-form label-position="top">
                    <el-form-item label="API Base URL">
                      <el-input v-model="settingsStore.apiBaseUrl" placeholder="https://api.siliconflow.cn">
                        <template #prepend>HTTPS</template>
                      </el-input>
                    </el-form-item>
                    <el-form-item label="API Key">
                      <el-input 
                        v-model="settingsStore.apiKey" 
                        type="password" 
                        show-password 
                        placeholder="sk-..." 
                      />
                      <div class="form-tip">密钥仅存储在本地，确保安全。</div>
                    </el-form-item>
                    <el-form-item label="默认模型">
                      <el-select v-model="settingsStore.modelType" style="width: 100%">
                        <el-option v-for="m in modelOptions" :key="m.value" :label="m.label" :value="m.value" />
                      </el-select>
                    </el-form-item>
                    <div class="form-footer">
                      <el-button plain size="small" icon="Refresh">测试连通性</el-button>
                    </div>
                  </el-form>
                </div>
              </div>

              <!-- 通知设置 -->
              <div v-else-if="activeTab === 'notification'" class="setting-group">
                <div class="group-title">推送渠道</div>
                <div class="setting-item">
                  <div class="item-info">
                    <span class="label">浏览器通知</span>
                    <span class="desc">在后台运行时接收系统弹窗提醒</span>
                  </div>
                  <div class="item-control">
                    <el-switch v-model="settingsStore.enableBrowserNotify" />
                  </div>
                </div>
                
                <div class="setting-item">
                  <div class="item-info">
                    <span class="label">邮件通知</span>
                    <span class="desc">接收日报和重大行情预警</span>
                  </div>
                  <div class="item-control">
                    <el-switch v-model="settingsStore.enableEmail" />
                  </div>
                </div>
                
                <div class="sub-setting-panel" v-if="settingsStore.enableEmail">
                  <el-input v-model="settingsStore.emailAddress" placeholder="your@email.com">
                    <template #prepend>邮箱地址</template>
                  </el-input>
                </div>
                
                <div class="divider"></div>
                <div class="group-title">风控阈值</div>
                <div class="threshold-card">
                  <div class="threshold-header">
                    <span>波动预警线</span>
                    <span class="highlight">{{ settingsStore.riskThreshold }}%</span>
                  </div>
                  <el-slider 
                    v-model="settingsStore.riskThreshold" 
                    :min="1" 
                    :max="20" 
                    :step="0.5"
                    show-stops
                  />
                </div>
              </div>

              <!-- 关于系统 -->
              <div v-else-if="activeTab === 'about'" class="setting-group about-group">
                <div class="about-hero">
                  <div class="app-logo">
                    <el-icon><TrendCharts /></el-icon>
                  </div>
                  <h3 class="app-title">StockAI Pro</h3>
                  <p class="app-desc">智能驱动的下一代股票分析平台</p>
                </div>
                
                <div class="version-list">
                  <div class="version-item">
                    <span>当前版本</span>
                    <span class="mono">v1.0.0</span>
                  </div>
                  <div class="version-item">
                    <span>构建时间</span>
                    <span class="mono">2026-01-25</span>
                  </div>
                  <div class="version-item">
                    <span>技术支持</span>
                    <span>StockAI Team</span>
                  </div>
                </div>
                
                <div class="about-actions">
                  <el-button @click="handleCheckUpdate">检查更新</el-button>
                  <el-button type="primary" plain>查看文档</el-button>
                </div>
              </div>

            </div>
          </transition>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.setting-container {
  width: 100%;
  height: calc(100vh - 160px); /* 适配视口高度，减去顶部栏和间距 */
  display: flex;
  align-items: flex-start;
  padding: 0;
}

.unified-settings-card {
  width: 100%;
  height: 100%;
  background: var(--bg-card);
  border-radius: 20px;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.04);
  display: flex;
  overflow: hidden;
  border: 1px solid var(--border-color);
}

/* Sidebar */
.settings-sidebar {
  width: 260px;
  background: var(--bg-sidebar);
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  padding: 24px 16px;
}

.sidebar-title {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 24px;
  padding-left: 12px;
}

.menu-list {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 10px;
  cursor: pointer;
  color: var(--text-regular);
  transition: all 0.2s;
  font-weight: 500;
}

.menu-item:hover {
  background: var(--bg-hover);
  color: var(--text-primary);
}

.menu-item.active {
  background: var(--bg-card);
  color: var(--primary-color);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.menu-icon {
  font-size: 18px;
}

.sidebar-footer {
  margin-top: auto;
  padding-top: 20px;
  border-top: 1px solid var(--border-color);
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px;
}

.user-avatar {
  background: var(--primary-color);
  font-weight: 600;
}

.user-info {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.user-role {
  font-size: 12px;
  color: var(--text-secondary);
}

/* Main Content */
.settings-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: var(--bg-card);
}

.main-header {
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  border-bottom: 1px solid var(--border-color);
}

.section-title {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0;
}

.content-scroll-area {
  flex: 1;
  overflow-y: auto;
  padding: 32px;
}

.tab-content {
  max-width: 600px;
  margin: 0 auto;
}

.group-title {
  font-size: 13px;
  font-weight: 700;
  color: var(--text-secondary);
  text-transform: uppercase;
  margin-bottom: 16px;
  letter-spacing: 0.5px;
}

.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.item-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.item-info .label {
  font-size: 15px;
  font-weight: 500;
  color: var(--text-primary);
}

.item-info .desc {
  font-size: 13px;
  color: var(--text-secondary);
}

.divider {
  height: 1px;
  background: var(--border-color);
  margin: 32px 0;
}

/* API Card */
.api-card {
  background: var(--bg-sidebar);
  padding: 24px;
  border-radius: 12px;
  border: 1px solid var(--border-color);
}

.form-tip {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 6px;
}

.form-footer {
  margin-top: 16px;
}

/* Notification */
.sub-setting-panel {
  background: var(--bg-sidebar);
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 24px;
}

.threshold-card {
  background: var(--bg-sidebar);
  padding: 20px;
  border-radius: 12px;
}

.threshold-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 14px;
  font-weight: 500;
}

.highlight {
  color: var(--primary-color);
  font-weight: 700;
}

/* About */
.about-group {
  text-align: center;
}

.about-hero {
  margin-bottom: 40px;
}

.app-logo {
  width: 64px;
  height: 64px;
  background: linear-gradient(135deg, var(--primary-color), var(--primary-dark));
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 32px;
  margin: 0 auto 16px;
  box-shadow: 0 8px 20px rgba(64, 158, 255, 0.3);
}

.app-title {
  font-size: 24px;
  font-weight: 800;
  margin-bottom: 8px;
  color: var(--text-primary);
}

.app-desc {
  color: var(--text-secondary);
}

.version-list {
  background: var(--bg-sidebar);
  border-radius: 12px;
  padding: 8px 0;
  margin-bottom: 32px;
  text-align: left;
}

.version-item {
  display: flex;
  justify-content: space-between;
  padding: 12px 24px;
  border-bottom: 1px solid var(--border-color);
  font-size: 14px;
}

.version-item:last-child {
  border-bottom: none;
}

.mono {
  font-family: monospace;
  color: var(--text-primary);
}

/* Animation */
.fade-scale-enter-active,
.fade-scale-leave-active {
  transition: all 0.2s ease;
}

.fade-scale-enter-from {
  opacity: 0;
  transform: scale(0.98);
}

.fade-scale-leave-to {
  opacity: 0;
  transform: scale(0.98);
}

/* Responsive */
@media (max-width: 800px) {
  .unified-settings-card {
    flex-direction: column;
    height: auto;
    min-height: 600px;
  }
  
  .settings-sidebar {
    width: 100%;
    border-right: none;
    border-bottom: 1px solid var(--border-color);
    padding: 16px;
  }
  
  .menu-list {
    flex-direction: row;
    overflow-x: auto;
  }
  
  .menu-item {
    flex-shrink: 0;
  }
  
  .sidebar-footer {
    display: none;
  }
  
  .content-scroll-area {
    padding: 20px;
  }
}
</style>