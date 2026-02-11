<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { stockService } from '../../services/stock'
import type { StockQuote, StockFilterParams } from '../../types/stock'

// --- 状态 ---
const loading = ref(false)
const tableData = ref<StockQuote[]>([])
const currentMarket = ref('ALL')
const searchQuery = ref('')
const selectedStock = ref<StockQuote | null>(null)

// 市场配置
const markets = [
  { label: '全部市场', value: 'ALL', icon: 'OfficeBuilding' },
  { label: '沪市 (SH)', value: 'SH', icon: 'School' },
  { label: '深市 (SZ)', value: 'SZ', icon: 'School' },
  { label: '美股 (US)', value: 'US', icon: 'Location' }, // Mock
  { label: '港股 (HK)', value: 'HK', icon: 'Location' }  // Mock
]

// 统计数据
const marketStats = computed(() => {
  const up = tableData.value.filter(s => s.change > 0).length
  const down = tableData.value.filter(s => s.change < 0).length
  const flat = tableData.value.filter(s => s.change === 0).length
  return { up, down, flat }
})

// --- API ---
const fetchData = async () => {
  loading.value = true
  try {
    const params: StockFilterParams = {
      searchQuery: searchQuery.value,
      market: currentMarket.value === 'ALL' ? undefined : currentMarket.value
    }
    const res = await stockService.getStockList(params)
    tableData.value = res.data
    // 默认选中第一个
    if (!selectedStock.value && tableData.value.length > 0) {
      selectedStock.value = tableData.value[0] || null
    }
  } catch (error) {
    ElMessage.error('获取股票数据失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})

// --- 交互 ---
const handleSearch = () => {
  fetchData()
}

const handleMarketChange = (market: string) => {
  currentMarket.value = market
  fetchData()
}

const handleRowClick = (row: StockQuote) => {
  selectedStock.value = row
}

const getChangeColor = (val: number) => {
  if (val > 0) return 'var(--success-color)'
  if (val < 0) return 'var(--danger-color)'
  return 'var(--text-secondary)'
}

const formatNumber = (num: number) => {
  if (num > 100000000) return (num / 100000000).toFixed(2) + '亿'
  if (num > 10000) return (num / 10000).toFixed(2) + '万'
  return num.toString()
}
</script>

<template>
  <div class="stock-workspace-container">
    <div class="workspace-card">
      
      <!-- 左侧边栏：市场与分类 -->
      <div class="workspace-sidebar">
        <div class="sidebar-header">
          <div class="sidebar-title">股票行情</div>
          <el-button type="primary" class="refresh-btn" size="small" :loading="loading" @click="fetchData">
            <el-icon><Refresh /></el-icon> 刷新
          </el-button>
        </div>

        <div class="sidebar-menu">
          <div class="menu-group-label">市场板块</div>
          <div 
            v-for="item in markets" 
            :key="item.value"
            class="menu-item"
            :class="{ active: currentMarket === item.value }"
            @click="handleMarketChange(item.value)"
          >
            <div class="menu-item-left">
              <el-icon class="menu-icon"><component :is="item.icon" /></el-icon>
              <span>{{ item.label }}</span>
            </div>
          </div>
        </div>

        <div class="sidebar-divider"></div>

        <!-- 市场概览 -->
        <div class="market-overview">
          <div class="overview-label">今日概览</div>
          <div class="overview-stats">
            <div class="stat-item up">
              <span class="count">{{ marketStats.up }}</span>
              <span class="label">上涨</span>
            </div>
            <div class="stat-item down">
              <span class="count">{{ marketStats.down }}</span>
              <span class="label">下跌</span>
            </div>
            <div class="stat-item flat">
              <span class="count">{{ marketStats.flat }}</span>
              <span class="label">平盘</span>
            </div>
          </div>
          <!-- 模拟大盘指数 -->
          <div class="index-card">
            <div class="index-header">
              <span>上证指数</span>
              <span class="index-change up">+1.2%</span>
            </div>
            <div class="index-value">3,245.67</div>
          </div>
        </div>
      </div>

      <!-- 右侧内容区 -->
      <div class="workspace-main">
        <div class="main-header">
          <div class="header-title">
            <h2>{{ markets.find(m => m.value === currentMarket)?.label }}</h2>
            <span class="header-count">{{ tableData.length }} 只股票</span>
          </div>
          <div class="header-actions">
            <el-input
              v-model="searchQuery"
              placeholder="搜索代码/名称..."
              class="search-input"
              clearable
              @input="handleSearch"
            >
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
          </div>
        </div>

        <div class="data-split-view">
          <!-- 列表区域 -->
          <div class="table-area">
            <el-table
              v-loading="loading"
              :data="tableData"
              height="100%"
              style="width: 100%"
              :header-cell-style="{ background: 'var(--bg-card)', borderBottom: '1px solid var(--border-color)', color: 'var(--text-regular)', height: '48px' }"
              :row-style="{ height: '56px', cursor: 'pointer' }"
              highlight-current-row
              @current-change="handleRowClick"
            >
              <el-table-column prop="code" label="代码" width="100">
                <template #default="{ row }">
                  <span class="code-text">{{ row.code }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="name" label="名称" min-width="120">
                <template #default="{ row }">
                  <span class="name-text">{{ row.name }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="price" label="最新价" width="100" align="right">
                <template #default="{ row }">
                  <span class="price-text" :style="{ color: getChangeColor(row.change) }">
                    {{ row.price.toFixed(2) }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="changePercent" label="涨跌幅" width="100" align="right">
                <template #default="{ row }">
                  <span class="change-tag" :style="{ 
                    backgroundColor: row.change > 0 ? 'rgba(103, 194, 58, 0.1)' : (row.change < 0 ? 'rgba(245, 108, 108, 0.1)' : '#f4f4f5'),
                    color: getChangeColor(row.change) 
                  }">
                    {{ row.change > 0 ? '+' : '' }}{{ row.changePercent.toFixed(2) }}%
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="volume" label="成交量" width="100" align="right">
                <template #default="{ row }">
                  <span class="sub-text">{{ formatNumber(row.volume) }}</span>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <!-- 详情预览区域 (右侧固定面板) -->
          <div class="detail-preview" v-if="selectedStock">
            <div class="detail-header">
              <div class="stock-title-group">
                <div class="stock-name-lg">{{ selectedStock.name }}</div>
                <div class="stock-code-lg">{{ selectedStock.code }}</div>
              </div>
              <div class="stock-price-lg" :style="{ color: getChangeColor(selectedStock.change) }">
                {{ selectedStock.price.toFixed(2) }}
                <small>{{ selectedStock.change > 0 ? '+' : '' }}{{ selectedStock.changePercent.toFixed(2) }}%</small>
              </div>
            </div>

            <div class="detail-grid">
              <div class="detail-item">
                <span class="label">今开</span>
                <span class="value">{{ selectedStock.open.toFixed(2) }}</span>
              </div>
              <div class="detail-item">
                <span class="label">最高</span>
                <span class="value">{{ selectedStock.high.toFixed(2) }}</span>
              </div>
              <div class="detail-item">
                <span class="label">最低</span>
                <span class="value">{{ selectedStock.low.toFixed(2) }}</span>
              </div>
              <div class="detail-item">
                <span class="label">成交额</span>
                <span class="value">{{ formatNumber(selectedStock.amount) }}</span>
              </div>
              <div class="detail-item">
                <span class="label">总市值</span>
                <span class="value">{{ formatNumber(selectedStock.marketCap) }}</span>
              </div>
              <div class="detail-item">
                <span class="label">市盈率</span>
                <span class="value">{{ selectedStock.pe }}</span>
              </div>
            </div>

            <div class="detail-chart-placeholder">
              <!-- 这里可以放简单的 K线图组件 -->
              <el-empty description="K线图表暂未加载" :image-size="80" />
            </div>
            
            <div class="detail-actions">
              <el-button type="primary" class="w-100">前往 AI 分析</el-button>
            </div>
          </div>
          
          <div class="detail-preview empty" v-else>
            <el-empty description="请选择一只股票查看详情" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.stock-workspace-container {
  width: 100%;
  height: calc(100vh - 160px);
  display: flex;
  align-items: flex-start;
}

.workspace-card {
  width: 100%;
  height: 100%;
  background: white;
  border-radius: 20px;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.04);
  display: flex;
  overflow: hidden;
  border: 1px solid var(--border-color);
}

/* Sidebar */
.workspace-sidebar {
  width: 240px;
  background: #f8fafc;
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  padding: 20px 16px;
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-left: 8px;
}

.sidebar-title {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
}

.refresh-btn {
  padding: 6px 12px;
  border-radius: 8px;
}

.menu-group-label {
  font-size: 12px;
  color: var(--text-secondary);
  margin-bottom: 8px;
  padding-left: 8px;
  font-weight: 600;
  text-transform: uppercase;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 10px 12px;
  margin-bottom: 4px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  color: var(--text-regular);
}

.menu-item:hover {
  background: rgba(0, 0, 0, 0.03);
  color: var(--text-primary);
}

.menu-item.active {
  background: white;
  color: var(--primary-color);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  font-weight: 500;
}

.menu-item-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.sidebar-divider {
  height: 1px;
  background: rgba(0, 0, 0, 0.05);
  margin: 20px 0;
}

.market-overview {
  padding: 0 4px;
}

.overview-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 12px;
}

.overview-stats {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-item .count {
  font-size: 16px;
  font-weight: 700;
}

.stat-item .label {
  font-size: 11px;
  color: var(--text-secondary);
}

.stat-item.up .count { color: var(--success-color); }
.stat-item.down .count { color: var(--danger-color); }
.stat-item.flat .count { color: var(--text-secondary); }

.index-card {
  background: white;
  border-radius: 12px;
  padding: 12px;
  border: 1px solid var(--border-color);
}

.index-header {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: var(--text-secondary);
  margin-bottom: 4px;
}

.index-change.up { color: var(--success-color); }

.index-value {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  font-family: 'DIN Alternate', sans-serif;
}

/* Main Content */
.workspace-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: white;
}

.main-header {
  height: 64px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  border-bottom: 1px solid var(--border-color);
}

.header-title {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.header-title h2 {
  font-size: 18px;
  font-weight: 700;
  margin: 0;
  color: var(--text-primary);
}

.header-count {
  font-size: 13px;
  color: var(--text-secondary);
}

.search-input {
  width: 220px;
}

/* Split View */
.data-split-view {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.table-area {
  flex: 1;
  border-right: 1px solid var(--border-color);
  overflow: hidden; /* 确保表格内部滚动 */
  height: 100%;
}

.code-text {
  font-weight: 600;
  color: var(--text-primary);
}

.name-text {
  font-weight: 500;
}

.price-text {
  font-family: 'DIN Alternate', sans-serif;
  font-weight: 700;
}

.change-tag {
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
}

.sub-text {
  color: var(--text-secondary);
  font-size: 13px;
}

/* Detail Preview */
.detail-preview {
  width: 280px;
  background: #fcfcfc;
  padding: 20px;
  display: flex;
  flex-direction: column;
  overflow-y: auto; /* 添加滚动条 */
}

.detail-preview.empty {
  justify-content: center;
  align-items: center;
}

.detail-header {
  margin-bottom: 24px;
}

.stock-name-lg {
  font-size: 20px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.stock-code-lg {
  font-size: 13px;
  color: var(--text-secondary);
  background: #e9e9eb;
  padding: 2px 6px;
  border-radius: 4px;
  display: inline-block;
}

.stock-price-lg {
  font-size: 32px;
  font-weight: 700;
  font-family: 'DIN Alternate', sans-serif;
  margin-top: 12px;
}

.stock-price-lg small {
  font-size: 14px;
  margin-left: 8px;
  font-weight: 600;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 24px;
}

.detail-item {
  display: flex;
  flex-direction: column;
}

.detail-item .label {
  font-size: 12px;
  color: var(--text-secondary);
  margin-bottom: 2px;
}

.detail-item .value {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.detail-chart-placeholder {
  flex: 1;
  background: white;
  border-radius: 12px;
  border: 1px solid var(--border-color);
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.w-100 { width: 100%; }

/* Responsive */
@media (max-width: 1000px) {
  .detail-preview {
    display: none;
  }
}

@media (max-width: 768px) {
  .stock-workspace-container {
    height: auto;
    display: block;
  }
  
  .workspace-card {
    flex-direction: column;
    height: auto;
  }
  
  .workspace-sidebar {
    width: 100%;
    border-right: none;
    border-bottom: 1px solid var(--border-color);
  }
  
  .workspace-main {
    min-height: 600px;
  }
}
</style>