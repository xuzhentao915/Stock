import type { ModelPrediction, PredictionRequest, BatchPredictionRequest } from '../types/analysis'

// 模拟数据
const MOCK_PREDICTIONS: ModelPrediction[] = [
  {
    id: 101,
    modelId: 1,
    stockCode: '600519',
    predictionTime: '2026-01-25 10:30:00',
    predictionDate: '2026-01-26',
    predictionValue: 1850.50,
    confidence: 0.85,
    predictionResult: '模型预测该股票短期内将呈现上涨趋势，建议关注。关键阻力位 1880。',
    createTime: '2026-01-25 10:30:00'
  },
  {
    id: 102,
    modelId: 1,
    stockCode: '000858',
    predictionTime: '2026-01-25 11:00:00',
    predictionDate: '2026-01-26',
    predictionValue: 160.20,
    confidence: 0.72,
    predictionResult: '当前处于震荡区间，建议观望。',
    createTime: '2026-01-25 11:00:00'
  }
]

const delay = (ms: number) => new Promise(resolve => setTimeout(resolve, ms))

export const aiAnalysisService = {
  /**
   * 单只股票预测
   */
  async predictStock(params: PredictionRequest): Promise<{ data: ModelPrediction }> {
    // return axios.get(`/ai/predict/${params.stockCode}/${params.modelId}`)
    
    await delay(1500) // 模拟计算耗时
    const isUp = Math.random() > 0.5
    const basePrice = 100 + Math.random() * 50
    const prediction: ModelPrediction = {
      id: Date.now(),
      modelId: params.modelId,
      stockCode: params.stockCode,
      predictionTime: new Date().toLocaleString(),
      predictionDate: new Date(Date.now() + 86400000).toLocaleDateString(),
      predictionValue: parseFloat((basePrice * (1 + (Math.random() * 0.1 - 0.05))).toFixed(2)),
      confidence: parseFloat((0.6 + Math.random() * 0.35).toFixed(2)),
      predictionResult: isUp 
        ? 'AI分析检测到多头信号，成交量配合放大，建议买入。' 
        : '技术指标显示超买，短期可能回调，建议减仓。',
      createTime: new Date().toLocaleString()
    }
    
    MOCK_PREDICTIONS.unshift(prediction)
    return { data: prediction }
  },

  /**
   * 批量预测
   */
  async batchPredictStocks(params: BatchPredictionRequest): Promise<{ data: ModelPrediction[] }> {
    console.log(params) // 模拟使用
    // return axios.post('/ai/batch-predict', params)
    await delay(2000)
    return { data: [] }
  },

  /**
   * 获取历史预测记录
   */
  async getPredictionList(params: any): Promise<{ data: ModelPrediction[], total: number }> {
    // return axios.get('/ai/predictions', { params })
    await delay(500)
    let list = [...MOCK_PREDICTIONS]
    if (params.stockCode) {
      list = list.filter(p => p.stockCode.includes(params.stockCode))
    }
    return { data: list, total: list.length }
  }
}
