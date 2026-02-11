export interface StockBasic {
  code: string
  name: string
  market: 'SH' | 'SZ' | 'HK' | 'US'
  industry: string
  listDate: string
  status: 'Trading' | 'Suspended' | 'Delisted'
}

export interface StockQuote {
  code: string
  name: string // 冗余方便展示
  price: number
  change: number // 涨跌额
  changePercent: number // 涨跌幅
  open: number
  high: number
  low: number
  volume: number // 成交量
  amount: number // 成交额
  marketCap: number // 总市值
  pe: number // 市盈率
  updateTime: string
}

export interface StockFilterParams {
  market?: string
  industry?: string
  searchQuery?: string
  page?: number
  pageSize?: number
  sortField?: string
  sortOrder?: 'asc' | 'desc'
}
