package com.stock.service;

import com.stock.utils.SiliconApiClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 股票数据采集服务
 */
@Service
public class StockDataCollectionService {
    
    @Autowired
    private SiliconApiClient siliconApiClient;
    
    /**
     * 获取股票实时行情数据
     * @param stockCode 股票代码
     * @return 实时行情数据
     * @throws Exception 异常
     */
    public String getRealTimeQuote(String stockCode) throws Exception {
        // API路径
        String path = "/api/v1/market/quote/realtime";
        
        // 请求参数
        Map<String, String> params = new HashMap<>();
        params.put("symbol", stockCode);
        params.put("fields", "symbol,name,price,change,change_rate,volume,amount,high,low,open,pre_close");
        
        // 调用API
        return siliconApiClient.doGet(path, params);
    }
    
    /**
     * 获取股票历史K线数据
     * @param stockCode 股票代码
     * @param period 周期（1min, 5min, 15min, 30min, 60min, day, week, month）
     * @param startDate 开始日期（格式：YYYY-MM-DD）
     * @param endDate 结束日期（格式：YYYY-MM-DD）
     * @return 历史K线数据
     * @throws Exception 异常
     */
    public String getHistoricalKline(String stockCode, String period, String startDate, String endDate) throws Exception {
        // API路径
        String path = "/api/v1/market/quote/history";
        
        // 请求参数
        Map<String, String> params = new HashMap<>();
        params.put("symbol", stockCode);
        params.put("period", period);
        params.put("start_date", startDate);
        params.put("end_date", endDate);
        params.put("fields", "symbol,date,open,high,low,close,volume,amount");
        
        // 调用API
        return siliconApiClient.doGet(path, params);
    }
    
    /**
     * 获取股票基本信息
     * @param stockCode 股票代码
     * @return 股票基本信息
     * @throws Exception 异常
     */
    public String getStockBasicInfo(String stockCode) throws Exception {
        // API路径
        String path = "/api/v1/finance/stock/basic";
        
        // 请求参数
        Map<String, String> params = new HashMap<>();
        params.put("symbol", stockCode);
        params.put("fields", "symbol,name,market,industry,list_date,total_share,float_share,eps,pe");
        
        // 调用API
        return siliconApiClient.doGet(path, params);
    }
    
    /**
     * 获取股票财务报表数据
     * @param stockCode 股票代码
     * @param reportType 报表类型（annual: 年报, quarterly: 季报）
     * @param year 年份
     * @param quarter 季度（1-4，年报为0）
     * @return 财务报表数据
     * @throws Exception 异常
     */
    public String getFinancialReport(String stockCode, String reportType, int year, int quarter) throws Exception {
        // API路径
        String path = "/api/v1/finance/report";
        
        // 请求参数
        Map<String, String> params = new HashMap<>();
        params.put("symbol", stockCode);
        params.put("report_type", reportType);
        params.put("year", String.valueOf(year));
        params.put("quarter", String.valueOf(quarter));
        params.put("fields", "symbol,report_date,total_assets,total_liabilities,net_assets,revenue,profit");
        
        // 调用API
        return siliconApiClient.doGet(path, params);
    }
    
    /**
     * 获取股票列表
     * @param market 市场（sh: 上海, sz: 深圳, cyb: 创业板, kcb: 科创板）
     * @param industry 行业
     * @param page 页码
     * @param pageSize 每页数量
     * @return 股票列表
     * @throws Exception 异常
     */
    public String getStockList(String market, String industry, int page, int pageSize) throws Exception {
        // API路径
        String path = "/api/v1/finance/stock/list";
        
        // 请求参数
        Map<String, String> params = new HashMap<>();
        if (market != null && !market.isEmpty()) {
            params.put("market", market);
        }
        if (industry != null && !industry.isEmpty()) {
            params.put("industry", industry);
        }
        params.put("page", String.valueOf(page));
        params.put("page_size", String.valueOf(pageSize));
        params.put("fields", "symbol,name,market,industry,list_date,status");
        
        // 调用API
        return siliconApiClient.doGet(path, params);
    }
}