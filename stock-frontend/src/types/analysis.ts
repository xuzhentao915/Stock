export interface ModelPrediction {
  id: number
  modelId: number
  stockCode: string
  predictionTime: string
  predictionDate: string
  predictionValue: number
  confidence: number
  predictionResult: string // JSON string or plain text description
  createTime: string
}

export interface PredictionRequest {
  stockCode: string
  modelId: number
}

export interface BatchPredictionRequest {
  stockCodes: string[]
  modelId: number
}

export interface AnalysisResult {
  prediction: number
  confidence: number
  signal: 'BUY' | 'SELL' | 'HOLD'
  analysis: string
  trend: 'UP' | 'DOWN' | 'FLAT'
}