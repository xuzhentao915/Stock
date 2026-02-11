<script setup lang="ts">
import { computed } from 'vue'

// 组件属性
const props = defineProps<{
  title?: string
  subtitle?: string
  icon?: string
  iconBg?: string
  color?: string
  gradientBg?: string
  illustrationType?: 'stock' | 'chart' | 'ai' | 'model' | 'notification'
}>()

// 默认属性值
const defaultProps = {
  icon: 'Document',
  iconBg: 'var(--primary-color)',
  color: 'var(--primary-color)',
  gradientBg: 'linear-gradient(135deg, var(--primary-light), rgba(64, 158, 255, 0.1))',
  illustrationType: 'stock' as const
}

// 计算属性
const cardProps = computed(() => ({
  ...defaultProps,
  ...props
}))

// 生成插画SVG
const getIllustrationSvg = () => {
  const type = cardProps.value.illustrationType
  
  switch (type) {
    case 'stock':
      return `
        <svg width="120" height="100" viewBox="0 0 120 100" fill="none" xmlns="http://www.w3.org/2000/svg">
          <!-- 背景 -->
          <rect x="0" y="0" width="120" height="100" rx="20" fill="var(--background-light)"/>
          <!-- 股票曲线 -->
          <path d="M20 60 C30 40, 40 50, 50 35 C60 20, 70 30, 80 25 C90 20, 100 30, 100 30" 
                stroke="${cardProps.value.color}" stroke-width="3" fill="none" stroke-linecap="round"/>
          <!-- 数据点 -->
          <circle cx="20" cy="60" r="4" fill="${cardProps.value.color}"/>
          <circle cx="50" cy="35" r="4" fill="${cardProps.value.color}"/>
          <circle cx="80" cy="25" r="4" fill="${cardProps.value.color}"/>
          <circle cx="100" cy="30" r="4" fill="${cardProps.value.color}"/>
          <!-- 底部数据条 -->
          <rect x="20" y="75" width="20" height="15" rx="3" fill="${cardProps.value.color}" opacity="0.3"/>
          <rect x="50" y="80" width="20" height="10" rx="3" fill="${cardProps.value.color}" opacity="0.3"/>
          <rect x="80" y="70" width="20" height="20" rx="3" fill="${cardProps.value.color}" opacity="0.3"/>
        </svg>
      `
    case 'chart':
      return `
        <svg width="120" height="100" viewBox="0 0 120 100" fill="none" xmlns="http://www.w3.org/2000/svg">
          <!-- 背景 -->
          <rect x="0" y="0" width="120" height="100" rx="20" fill="var(--background-light)"/>
          <!-- 柱状图 -->
          <rect x="20" y="50" width="15" height="30" rx="3" fill="${cardProps.value.color}"/>
          <rect x="45" y="40" width="15" height="40" rx="3" fill="${cardProps.value.color}"/>
          <rect x="70" y="60" width="15" height="20" rx="3" fill="${cardProps.value.color}"/>
          <rect x="95" y="30" width="15" height="50" rx="3" fill="${cardProps.value.color}"/>
          <!-- 折线 -->
          <path d="M20 50 L45 40 L70 60 L95 30" 
                stroke="var(--text-secondary)" stroke-width="2" fill="none" stroke-dasharray="5 5"/>
          <!-- 数据点 -->
          <circle cx="20" cy="50" r="4" fill="${cardProps.value.color}"/>
          <circle cx="45" cy="40" r="4" fill="${cardProps.value.color}"/>
          <circle cx="70" cy="60" r="4" fill="${cardProps.value.color}"/>
          <circle cx="95" cy="30" r="4" fill="${cardProps.value.color}"/>
        </svg>
      `
    case 'ai':
      return `
        <svg width="120" height="100" viewBox="0 0 120 100" fill="none" xmlns="http://www.w3.org/2000/svg">
          <!-- 背景 -->
          <rect x="0" y="0" width="120" height="100" rx="20" fill="var(--background-light)"/>
          <!-- AI 大脑 -->
          <circle cx="60" cy="40" r="25" fill="${cardProps.value.color}" opacity="0.2"/>
          <circle cx="60" cy="40" r="20" fill="${cardProps.value.color}" opacity="0.3"/>
          <circle cx="60" cy="40" r="15" fill="${cardProps.value.color}" opacity="0.4"/>
          <!-- 电路线条 -->
          <path d="M35 65 L85 65" stroke="${cardProps.value.color}" stroke-width="2" fill="none"/>
          <path d="M35 65 L35 85" stroke="${cardProps.value.color}" stroke-width="2" fill="none"/>
          <path d="M85 65 L85 85" stroke="${cardProps.value.color}" stroke-width="2" fill="none"/>
          <path d="M60 65 L60 85" stroke="${cardProps.value.color}" stroke-width="2" fill="none"/>
          <!-- 连接点 -->
          <circle cx="35" cy="65" r="3" fill="${cardProps.value.color}"/>
          <circle cx="85" cy="65" r="3" fill="${cardProps.value.color}"/>
          <circle cx="60" cy="65" r="3" fill="${cardProps.value.color}"/>
          <circle cx="35" cy="85" r="3" fill="${cardProps.value.color}"/>
          <circle cx="85" cy="85" r="3" fill="${cardProps.value.color}"/>
          <circle cx="60" cy="85" r="3" fill="${cardProps.value.color}"/>
        </svg>
      `
    case 'model':
      return `
        <svg width="120" height="100" viewBox="0 0 120 100" fill="none" xmlns="http://www.w3.org/2000/svg">
          <!-- 背景 -->
          <rect x="0" y="0" width="120" height="100" rx="20" fill="var(--background-light)"/>
          <!-- 模型层次 -->
          <rect x="20" y="60" width="80" height="15" rx="3" fill="${cardProps.value.color}" opacity="0.3"/>
          <rect x="30" y="40" width="60" height="15" rx="3" fill="${cardProps.value.color}" opacity="0.5"/>
          <rect x="40" y="20" width="40" height="15" rx="3" fill="${cardProps.value.color}" opacity="0.7"/>
          <!-- 连接线 -->
          <path d="M60 35 L60 40" stroke="${cardProps.value.color}" stroke-width="2" fill="none"/>
          <path d="M60 55 L60 60" stroke="${cardProps.value.color}" stroke-width="2" fill="none"/>
          <!-- 节点 -->
          <circle cx="50" cy="27.5" r="4" fill="${cardProps.value.color}"/>
          <circle cx="70" cy="27.5" r="4" fill="${cardProps.value.color}"/>
          <circle cx="40" cy="47.5" r="4" fill="${cardProps.value.color}"/>
          <circle cx="60" cy="47.5" r="4" fill="${cardProps.value.color}"/>
          <circle cx="80" cy="47.5" r="4" fill="${cardProps.value.color}"/>
        </svg>
      `
    case 'notification':
      return `
        <svg width="120" height="100" viewBox="0 0 120 100" fill="none" xmlns="http://www.w3.org/2000/svg">
          <!-- 背景 -->
          <rect x="0" y="0" width="120" height="100" rx="20" fill="var(--background-light)"/>
          <!-- 通知铃铛 -->
          <path d="M60 20 C70 20, 80 30, 80 40 C80 50, 75 60, 60 60 C45 60, 40 50, 40 40 C40 30, 50 20, 60 20 Z" 
                stroke="${cardProps.value.color}" stroke-width="2" fill="none"/>
          <circle cx="60" cy="65" r="5" fill="${cardProps.value.color}"/>
          <!-- 波浪线 -->
          <path d="M30 80 C40 75, 50 85, 60 80 C70 75, 80 85, 90 80" 
                stroke="${cardProps.value.color}" stroke-width="2" fill="none"/>
          <!-- 点 -->
          <circle cx="50" cy="75" r="3" fill="${cardProps.value.color}"/>
          <circle cx="60" cy="75" r="3" fill="${cardProps.value.color}"/>
          <circle cx="70" cy="75" r="3" fill="${cardProps.value.color}"/>
        </svg>
      `
    default:
      return ''
  }
}
</script>

<template>
  <div 
    class="illustrated-card"
    :style="{ background: cardProps.gradientBg }"
  >
    <!-- 卡片头部 -->
    <div v-if="cardProps.title || cardProps.subtitle" class="card-header">
      <div class="header-content">
        <h3 v-if="cardProps.title" class="card-title">{{ cardProps.title }}</h3>
        <p v-if="cardProps.subtitle" class="card-subtitle">{{ cardProps.subtitle }}</p>
      </div>
      <div 
        v-if="cardProps.icon" 
        class="header-icon"
        :style="{ background: cardProps.iconBg }"
      >
        <el-icon><component :is="cardProps.icon" /></el-icon>
      </div>
    </div>
    
    <!-- 卡片内容 -->
    <div class="card-content">
      <!-- 插画 -->
      <div class="illustration-wrapper" v-html="getIllustrationSvg()"></div>
      
      <!-- 插槽内容 -->
      <slot></slot>
    </div>
  </div>
</template>

<style scoped>
.illustrated-card {
  border-radius: var(--border-radius-md);
  transition: all var(--transition-base);
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-sm);
  padding: 20px;
  overflow: hidden;
}

.illustrated-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}

/* 卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  gap: 16px;
}

.header-content {
  flex: 1;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 4px 0;
}

.card-subtitle {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
}

.header-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: var(--border-radius-sm);
  font-size: 20px;
  color: white;
  box-shadow: var(--shadow-sm);
  flex-shrink: 0;
}

/* 卡片内容 */
.card-content {
  display: flex;
  align-items: center;
  gap: 20px;
  min-height: 120px;
}

/* 插画 */
.illustration-wrapper {
  flex-shrink: 0;
  width: 120px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .card-content {
    flex-direction: column;
    text-align: center;
  }
  
  .illustration-wrapper {
    order: -1;
  }
}
</style>