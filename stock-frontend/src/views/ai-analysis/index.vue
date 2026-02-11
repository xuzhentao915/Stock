<script setup lang="ts">
import { ref, onMounted, reactive, computed, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { aiAnalysisService } from '../../services/analysis'
import { modelService } from '../../services/model'
import type { ModelPrediction } from '../../types/analysis'
import type { ModelInfo } from '../../types/model'

// --- 状态管理 ---
const loading = ref(false)
const analyzing = ref(false)
const models = ref<ModelInfo[]>([])
const historyData = ref<ModelPrediction[]>([])

// 表单状态
const form = reactive({
  stockCode: '',
  modelId: undefined as number | undefined
})

// 当前分析结果
const currentResult = ref<ModelPrediction | null>(null)

// --- 生命周期 ---
onMounted(async () => {
  await fetchModels()
  await fetchHistory()
})

// --- API 方法 ---

// 1. 获取模型
const fetchModels = async () => {
  try {
    const res = await modelService.getModelList({ status: 1 })
    models.value = res.data
    if (models.value.length > 0) {
      form.modelId = models.value[0]?.id
    }
  } catch (e) {
    ElMessage.error('获取模型列表失败')
  }
}

// 2. 获取历史
const fetchHistory = async () => {
  loading.value = true
  try {
    const res = await aiAnalysisService.getPredictionList({})
    historyData.value = res.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

// 3. 执行分析
const handleAnalyze = async (code?: string) => {
  const targetCode = code || form.stockCode
  if (!targetCode) {
    ElMessage.warning('请输入股票代码')
    return
  }
  if (!form.modelId) {
    ElMessage.warning('请选择分析模型')
    return
  }

  analyzing.value = true
  form.stockCode = targetCode // 确保同步到表单
  
  try {
    const res = await aiAnalysisService.predictStock({
      stockCode: targetCode,
      modelId: form.modelId
    })
    currentResult.value = res.data
    ElMessage.success('分析完成')
    fetchHistory()
    
    // 等待 DOM 更新后渲染图表
    nextTick(() => {
      initAndRenderChart(res.data)
    })
  } catch (e) {
    ElMessage.error('分析失败，请稍后重试')
  } finally {
    analyzing.value = false
  }
}

// 4. 重置 (一体化模式下即清空当前分析)
const handleReset = () => {
  currentResult.value = null
  form.stockCode = ''
}

// 5. 复制报告
const handleCopyReport = () => {
  if (currentResult.value?.predictionResult) {
    navigator.clipboard.writeText(currentResult.value.predictionResult)
    ElMessage.success('报告已复制到剪贴板')
  }
}

// --- 图表逻辑 ---
let chartInstance: echarts.ECharts | null = null

const initAndRenderChart = (prediction: ModelPrediction) => {
  const chartDom = document.getElementById('analysis-chart')
  if (!chartDom) return
  
  if (chartInstance) {
    chartInstance.dispose()
  }
  chartInstance = echarts.init(chartDom)
  
  // 生成模拟数据
  const basePrice = prediction.predictionValue
  const historyDataArr = generateMockHistory(basePrice)
  const dates = historyDataArr.dates
  const values = historyDataArr.values
  
  const allDates = [...dates, '预测(T+1)']
  const lastHistoryValue = values[values.length - 1]
  const historySeriesData = [...values, null]
  const predictionSeriesData = new Array(values.length - 1).fill(null)
  predictionSeriesData.push(lastHistoryValue)
  predictionSeriesData.push(prediction.predictionValue)

  const option: echarts.EChartsOption = {
    grid: { top: 40, right: 20, bottom: 20, left: 40, containLabel: true },
    tooltip: { trigger: 'axis', backgroundColor: 'rgba(255, 255, 255, 0.95)' },
    xAxis: {
      type: 'category',
      data: allDates,
      axisLine: { lineStyle: { color: '#E4E7ED' } },
      axisLabel: { color: '#909399' }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { type: 'dashed', color: '#F2F6FC' } },
      scale: true
    },
    series: [
      {
        name: '历史走势',
        type: 'line',
        data: historySeriesData,
        smooth: true,
        symbol: 'none',
        lineStyle: { width: 3, color: '#909399' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(144, 147, 153, 0.2)' },
            { offset: 1, color: 'rgba(144, 147, 153, 0)' }
          ])
        }
      },
      {
        name: 'AI预测',
        type: 'line',
        data: predictionSeriesData,
        lineStyle: { width: 3, type: 'dashed', color: '#409EFF' },
        itemStyle: { color: '#409EFF', borderWidth: 2, borderColor: '#fff' },
        label: { show: true, position: 'top', formatter: '¥{c}', backgroundColor: '#409EFF', color: '#fff', padding: [4, 8], borderRadius: 4 }
      }
    ]
  }
  
  chartInstance.setOption(option)
}

const generateMockHistory = (basePrice: number) => {
  const dates = []
  const values = []
  const now = new Date()
  for (let i = 14; i >= 0; i--) {
    const d = new Date(now.getTime() - i * 24 * 3600 * 1000)
    dates.push(`${d.getMonth() + 1}-${d.getDate()}`)
    const noise = (Math.random() - 0.5) * basePrice * 0.1
    values.push(parseFloat((basePrice + noise).toFixed(2)))
  }
  return { dates, values }
}

const currentModelName = computed(() => {
  return models.value.find(m => m.id === currentResult.value?.modelId)?.modelName || 'Unknown Model'
})

const trendInfo = computed(() => {
  if (!currentResult.value) return { text: '--', color: '#909399', bg: '#f4f4f5', icon: 'Minus' }
  const text = currentResult.value.predictionResult
  if (text.includes('买入') || text.includes('上涨')) return { text: '看涨', color: '#67C23A', icon: 'Top' }
  if (text.includes('减仓') || text.includes('下跌')) return { text: '看跌', color: '#F56C6C', icon: 'Bottom' }
  return { text: '震荡', color: '#E6A23C', icon: 'Right' }
})
</script>

<template>
  <div class="ai-workspace-container">
    <div class="workspace-card">
      
      <!-- 左侧边栏：历史与搜索 -->
      <div class="workspace-sidebar">
        <div class="sidebar-header">
          <div class="sidebar-title">AI 分析工作台</div>
        </div>

        <!-- 搜索区域 -->
        <div class="search-section">
          <el-select v-model="form.modelId" placeholder="选择分析模型" class="mb-12 w-100">
            <el-option v-for="m in models" :key="m.id" :label="m.modelName" :value="m.id" />
          </el-select>
          <div class="search-input-group">
            <el-input 
              v-model="form.stockCode" 
              placeholder="输入股票代码..." 
              @keyup.enter="handleAnalyze()"
            >
              <template #suffix>
                <el-icon class="cursor-pointer" @click="handleAnalyze()"><Search /></el-icon>
              </template>
            </el-input>
            <el-button type="primary" :loading="analyzing" @click="handleAnalyze()" class="ml-8">分析</el-button>
          </div>
        </div>

        <div class="sidebar-divider"></div>

        <!-- 历史列表 -->
        <div class="history-section">
          <div class="section-label">最近分析记录</div>
          <div class="history-list">
            <div 
              v-for="item in historyData" 
              :key="item.id" 
              class="history-item"
              :class="{ active: currentResult?.stockCode === item.stockCode }"
              @click="handleAnalyze(item.stockCode)"
            >
              <div class="item-header">
                <span class="stock-code">{{ item.stockCode }}</span>
                <span class="price">¥{{ item.predictionValue }}</span>
              </div>
              <div class="item-footer">
                <span class="time">{{ item.predictionTime.split(' ')[0] }}</span>
                <span class="confidence">{{ (item.confidence * 100).toFixed(0) }}% 信心</span>
              </div>
            </div>
            <el-empty v-if="historyData.length === 0" description="暂无记录" :image-size="60" />
          </div>
        </div>
      </div>

      <!-- 右侧内容区 -->
      <div class="workspace-main">
        <transition name="fade-scale" mode="out-in">
          <!-- 结果显示 -->
          <div v-if="currentResult" :key="currentResult.stockCode" class="analysis-results">
            <!-- 头部 -->
            <div class="results-header">
              <div class="header-info">
                <h2 class="stock-title">{{ currentResult.stockCode }} <small>分析报告</small></h2>
                <div class="model-tag">
                  <el-icon><Cpu /></el-icon> {{ currentModelName }}
                </div>
              </div>
              <el-button link type="primary" @click="handleReset">清空视图</el-button>
            </div>

            <!-- KPI 栏 -->
            <div class="kpi-grid">
              <div class="kpi-box">
                <div class="kpi-label">预测价 (T+1)</div>
                <div class="kpi-value primary">¥ {{ currentResult.predictionValue }}</div>
              </div>
              <div class="kpi-box">
                <div class="kpi-label">趋势信号</div>
                <div class="kpi-value" :style="{ color: trendInfo.color }">
                  <el-icon><component :is="trendInfo.icon" /></el-icon> {{ trendInfo.text }}
                </div>
              </div>
              <div class="kpi-box">
                <div class="kpi-label">置信度</div>
                <div class="kpi-value">{{ (currentResult.confidence * 100).toFixed(1) }}%</div>
              </div>
            </div>

            <!-- 图表与报告 -->
            <div class="main-grid">
              <el-card shadow="never" class="chart-panel">
                <template #header>价格趋势预测</template>
                <div id="analysis-chart" class="chart-container"></div>
              </el-card>

              <el-card shadow="never" class="report-panel">
                <template #header>
                  <div class="flex-between">
                    <span>AI 决策建议</span>
                    <el-button link type="primary" @click="handleCopyReport">复制</el-button>
                  </div>
                </template>
                <div class="report-text">{{ currentResult.predictionResult }}</div>
              </el-card>
            </div>
          </div>

          <!-- 初始空状态 -->
          <div v-else class="empty-workspace">
            <div class="hero-content">
              <el-icon class="hero-icon"><MagicStick /></el-icon>
              <h2>开启 AI 智能分析</h2>
              <p>在左侧输入股票代码并选择模型，即刻获取深度学习驱动的趋势预测。</p>
              <div class="quick-tips">
                <span>快速尝试:</span>
                <el-tag size="small" effect="plain" class="cursor-pointer" @click="handleAnalyze('600519')">贵州茅台</el-tag>
                <el-tag size="small" effect="plain" class="cursor-pointer" @click="handleAnalyze('300750')">宁德时代</el-tag>
              </div>
            </div>
          </div>
        </transition>
      </div>

    </div>
  </div>
</template>

<style scoped>
.ai-workspace-container {
  width: 100%;
  height: calc(100vh - 160px);
  display: flex;
  align-items: flex-start;
}

.workspace-card {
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
.workspace-sidebar {
  width: 300px;
  background: var(--bg-sidebar);
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  padding: 24px 20px;
}

.sidebar-title {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 24px;
}

.search-section {
  margin-bottom: 24px;
}

.search-input-group {
  display: flex;
}

.mb-12 { margin-bottom: 12px; }
.w-100 { width: 100%; }
.ml-8 { margin-left: 8px; }

.sidebar-divider {
  height: 1px;
  background: var(--border-color);
  margin-bottom: 24px;
}

.history-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.section-label {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-secondary);
  text-transform: uppercase;
  margin-bottom: 12px;
  letter-spacing: 0.5px;
}

.history-list {
  flex: 1;
  overflow-y: auto;
  padding-right: 4px;
}

.history-item {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 12px;
  padding: 12px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.history-item:hover {
  border-color: var(--primary-color);
  transform: translateX(4px);
  background: var(--bg-hover);
}

.history-item.active {
  border-color: var(--primary-color);
  background: var(--bg-hover);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.1);
}

.item-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
}

.stock-code { font-weight: 700; color: var(--text-primary); }
.price { font-weight: 800; color: var(--primary-color); font-family: 'DIN Alternate', sans-serif; }

.item-footer {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: var(--text-secondary);
}

/* Main Content */
.workspace-main {
  flex: 1;
  background: var(--bg-card);
  position: relative;
  overflow-y: auto;
}

.analysis-results {
  padding: 32px;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.stock-title {
  font-size: 28px;
  font-weight: 800;
  margin: 0 0 8px 0;
  color: var(--text-primary);
}

.stock-title small {
  font-size: 14px;
  color: var(--text-secondary);
  font-weight: 400;
  margin-left: 8px;
}

.model-tag {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--text-regular);
  background: var(--bg-input);
  padding: 4px 12px;
  border-radius: 20px;
  width: fit-content;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.kpi-box {
  background: var(--bg-sidebar);
  padding: 20px;
  border-radius: 16px;
  text-align: center;
  border: 1px solid var(--border-color);
}

.kpi-label { font-size: 12px; font-weight: 600; color: var(--text-secondary); margin-bottom: 8px; }
.kpi-value { font-size: 24px; font-weight: 800; display: flex; align-items: center; justify-content: center; gap: 8px; color: var(--text-primary); }
.kpi-value.primary { color: var(--primary-color); font-family: 'DIN Alternate', sans-serif; }

.main-grid {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 24px;
}

.chart-panel, .report-panel {
  border-radius: 16px;
  border: 1px solid var(--border-color);
  background: var(--bg-card);
}

.chart-container { height: 350px; width: 100%; }

.report-text {
  font-size: 15px;
  line-height: 1.8;
  color: var(--text-primary);
  background: var(--bg-sidebar);
  padding: 16px;
  border-radius: 12px;
  min-height: 200px;
}

.flex-between { display: flex; justify-content: space-between; align-items: center; width: 100%; }

/* Empty Workspace */
.empty-workspace {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.hero-content { max-width: 460px; }
.hero-icon { font-size: 64px; color: var(--primary-color); margin-bottom: 24px; opacity: 0.8; }
.hero-content h2 { font-size: 24px; font-weight: 800; margin-bottom: 12px; color: var(--text-primary); }
.hero-content p { color: var(--text-secondary); margin-bottom: 32px; line-height: 1.6; }

.quick-tips { display: flex; align-items: center; justify-content: center; gap: 12px; font-size: 13px; color: var(--text-secondary); }

/* Transitions */
.fade-scale-enter-active, .fade-scale-leave-active { transition: all 0.3s ease; }
.fade-scale-enter-from { opacity: 0; transform: scale(0.98); }
.fade-scale-leave-to { opacity: 0; transform: scale(0.98); }

@media (max-width: 1200px) {
  .main-grid { grid-template-columns: 1fr; }
  .kpi-grid { grid-template-columns: 1fr 1fr; }
}
</style>