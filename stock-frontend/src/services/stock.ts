import http from './axios'
import type { StockBasic, StockQuote, StockFilterParams } from '../types/stock'

export const stockService = {
  /**
   * 获取股票列表
   */
  async getStockList(params: StockFilterParams): Promise<{ data: StockQuote[], total: number }> {
    return http.get('/stock/list', { params })
  },
  
  /**
   * 获取单只股票详情
   */
  async getStockDetail(code: string): Promise<StockQuote | null> {
    const res = await http.get(`/stock/${code}`)
    return res.data
  },

  /**
   * 刷新股票数据 (触发后端采集)
   */
  async refreshStockData(): Promise<boolean> {
    return http.post('/stock/refresh')
  }
}