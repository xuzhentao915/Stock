<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { Bell, Warning, Document } from '@element-plus/icons-vue'

// ECharts 图表实例
const marketChart = ref<echarts.ECharts | null>(null)
const predictionChart = ref<echarts.ECharts | null>(null)

// 关键指标数据
const metrics = [
  { title: '总股票数量', value: '2,847', icon: 'Document', color: '#409EFF', trend: '+5.2%' },
  { title: '今日涨幅', value: '1.23%', icon: 'TrendCharts', color: '#67C23A', trend: '+0.3%' },
  { title: 'AI预测准确率', value: '89.5%', icon: 'Cpu', color: '#E6A23C', trend: '+2.1%' },
  { title: '活跃模型数', value: '12', icon: 'Connection', color: '#F56C6C', trend: '+1' }
]

// 热门股票数据
const hotStocks = [
  { code: '600519', name: '贵州茅台', price: '1,789.50', change: '+2.34%', volume: '12.5万手' },
  { code: '000858', name: '五粮液', price: '168.20', change: '+1.89%', volume: '28.3万手' },
  { code: '000001', name: '平安银行', price: '12.45', change: '-0.64%', volume: '156.7万手' },
  { code: '601318', name: '中国平安', price: '45.67', change: '+0.92%', volume: '45.2万手' },
  { code: '002415', name: '海康威视', price: '34.56', change: '+3.12%', volume: '32.8万手' }
]

// 窗口 resize 处理
const handleResize = () => {
  marketChart.value?.resize()
  predictionChart.value?.resize()
}

// 初始化图表
onMounted(() => {
  marketChart.value = initMarketChart()
  predictionChart.value = initPredictionChart()
  window.addEventListener('resize', handleResize)
})

// 清理资源
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  marketChart.value?.dispose()
  predictionChart.value?.dispose()
})

// 市场概览图表
const initMarketChart = (): echarts.ECharts | null => {
  const chartDom = document.getElementById('market-chart')
  if (!chartDom) return null
  
  const chart = echarts.init(chartDom)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#6a7985'
        }
      }
    },
    legend: {
      data: ['上证指数', '深证成指'],
      top: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: [
      {
        type: 'category',
        boundaryGap: false,
        data: ['09:30', '10:30', '11:30', '13:30', '14:30', '15:00']
      }
    ],
    yAxis: [
      {
        type: 'value'
      }
    ],
    series: [
      {
        name: '上证指数',
        type: 'line',
        stack: 'Total',
        smooth: true,
        lineStyle: {
          width: 3,
          color: '#409EFF'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ])
        },
        emphasis: {
          focus: 'series'
        },
        data: [3200, 3215, 3208, 3225, 3230, 3245]
      },
      {
        name: '深证成指',
        type: 'line',
        stack: 'Total',
        smooth: true,
        lineStyle: {
          width: 3,
          color: '#67C23A'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
          ])
        },
        emphasis: {
          focus: 'series'
        },
        data: [11000, 11050, 11020, 11080, 11100, 11150]
      }
    ]
  }
  
  chart.setOption(option)
  return chart
}

// AI预测概览图表
const initPredictionChart = (): echarts.ECharts | null => {
  const chartDom = document.getElementById('prediction-chart')
  if (!chartDom) return null
  
  const chart = echarts.init(chartDom)
  const option = {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      top: '5%',
      left: 'center'
    },
    series: [
      {
        name: '预测结果分布',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 20,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          { value: 65, name: '看涨', itemStyle: { color: '#67C23A' } },
          { value: 25, name: '看跌', itemStyle: { color: '#F56C6C' } },
          { value: 10, name: '震荡', itemStyle: { color: '#E6A23C' } }
        ]
      }
    ]
  }
  
  chart.setOption(option)
  return chart
}
</script>

<template>
  <div class="dashboard-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>仪表盘</h2>
      <p>欢迎使用AI智能股票分析系统，以下是今日市场概览</p>
    </div>
    
    <!-- 关键指标卡片 -->
    <div class="metrics-grid">
      <el-card
        v-for="(metric, index) in metrics"
        :key="index"
        class="metric-card"
        shadow="hover"
      >
        <div class="metric-content">
          <div class="metric-left">
            <div class="metric-icon" :style="{ backgroundColor: metric.color + '20', color: metric.color }">
              <el-icon><component :is="metric.icon" /></el-icon>
            </div>
            <div class="metric-info">
              <div class="metric-title">{{ metric.title }}</div>
              <div class="metric-value">{{ metric.value }}</div>
            </div>
          </div>
          <div class="metric-right">
            <div class="metric-trend" :class="metric.trend.includes('+') ? 'trend-up' : 'trend-down'">
              {{ metric.trend }}
            </div>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 图表区域 -->
    <div class="charts-grid">
      <!-- 市场概览图表 -->
      <el-card class="chart-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span>市场概览</span>
            <el-button type="text" size="small">查看详情</el-button>
          </div>
        </template>
        <div class="chart-content">
          <div id="market-chart" class="chart"></div>
        </div>
      </el-card>
      
      <!-- AI预测概览图表 -->
      <el-card class="chart-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span>AI预测概览</span>
            <el-button type="text" size="small">查看详情</el-button>
          </div>
        </template>
        <div class="chart-content">
          <div id="prediction-chart" class="chart"></div>
        </div>
      </el-card>
    </div>
    
    <!-- 底部区域 -->
    <div class="bottom-grid">
      <!-- 热门股票 -->
      <el-card class="content-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span>热门股票</span>
            <el-button type="text" size="small">查看全部</el-button>
          </div>
        </template>
        <div class="stocks-table">
          <el-table :data="hotStocks" stripe border style="width: 100%">
            <el-table-column prop="code" label="股票代码" width="120"></el-table-column>
            <el-table-column prop="name" label="股票名称" width="150"></el-table-column>
            <el-table-column prop="price" label="当前价格" width="150"></el-table-column>
            <el-table-column prop="change" label="涨跌幅" width="120">
              <template #default="scope">
                <span :class="scope.row.change.includes('+') ? 'change-up' : 'change-down'">
                  {{ scope.row.change }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="volume" label="成交量" width="150"></el-table-column>
          </el-table>
        </div>
      </el-card>
      
      <!-- 系统提示 -->
      <el-card class="content-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span>系统提示</span>
          </div>
        </template>
        <div class="system-tips">
          <div class="tip-item">
            <el-icon class="tip-icon"><Bell /></el-icon>
            <div class="tip-content">
              <div class="tip-title">模型更新提醒</div>
              <div class="tip-desc">您的AI预测模型已更新到最新版本，准确率提升2.1%</div>
            </div>
          </div>
          <div class="tip-item">
            <el-icon class="tip-icon"><Warning /></el-icon>
            <div class="tip-content">
              <div class="tip-title">市场风险提示</div>
              <div class="tip-desc">今日市场波动较大，建议密切关注持仓股票</div>
            </div>
          </div>
          <div class="tip-item">
            <el-icon class="tip-icon"><Document /></el-icon>
            <div class="tip-content">
              <div class="tip-title">数据更新通知</div>
              <div class="tip-desc">最新财务数据已更新，共涉及125家上市公司</div>
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.dashboard-container {
  width: 100%;
}

/* 页面标题 */
.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.page-header p {
  font-size: 14px;
  color: #606266;
  margin: 0;
}

/* 关键指标卡片 */
.metrics-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.metric-card {
  border-radius: 12px;
  transition: all 0.3s ease;
}

.metric-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.metric-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.metric-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.metric-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 48px;
  height: 48px;
  border-radius: 8px;
  font-size: 24px;
}

.metric-info {
  display: flex;
  flex-direction: column;
}

.metric-title {
  font-size: 14px;
  color: #606266;
  margin-bottom: 4px;
}

.metric-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.metric-trend {
  font-size: 14px;
  font-weight: 500;
}

.trend-up {
  color: #67C23A;
}

.trend-down {
  color: #F56C6C;
}

/* 图表区域 */
.charts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.chart-card {
  border-radius: 12px;
  transition: all 0.3s ease;
}

.chart-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.chart-content {
  padding: 10px 0;
}

.chart {
  width: 100%;
  height: 300px;
}

/* 底部区域 */
.bottom-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
}

.content-card {
  border-radius: 12px;
  transition: all 0.3s ease;
}

.content-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 股票表格 */
.stocks-table {
  overflow-x: auto;
}

.change-up {
  color: #67C23A;
}

.change-down {
  color: #F56C6C;
}

/* 系统提示 */
.system-tips {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.tip-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.tip-item:hover {
  background-color: #ecf5ff;
}

.tip-icon {
  font-size: 20px;
  color: #409EFF;
  margin-top: 2px;
}

.tip-content {
  flex: 1;
}

.tip-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.tip-desc {
  font-size: 13px;
  color: #606266;
  line-height: 1.4;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .bottom-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .metrics-grid {
    grid-template-columns: 1fr;
  }
  
  .charts-grid {
    grid-template-columns: 1fr;
  }
  
  .chart {
    height: 250px;
  }
}
</style>