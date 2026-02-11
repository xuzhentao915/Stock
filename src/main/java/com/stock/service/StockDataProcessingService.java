package com.stock.service;

import com.stock.entity.StockBasic;
import com.stock.entity.StockQuote;

/**
 * 股票数据处理服务
 */
public interface StockDataProcessingService {
    
    /**
     * 处理股票基本信息数据
     * @param jsonData API返回的JSON数据
     * @return 处理后的股票基本信息实体
     */
    StockBasic processStockBasicData(String jsonData);
    
    /**
     * 处理股票实时行情数据
     * @param jsonData API返回的JSON数据
     * @return 处理后的股票行情实体
     */
    StockQuote processStockQuoteData(String jsonData);
    
    /**
     * 处理股票历史K线数据
     * @param jsonData API返回的JSON数据
     * @param stockCode 股票代码
     * @return 处理后的股票行情实体列表数量
     */
    int processHistoricalKlineData(String jsonData, String stockCode);
    
    /**
     * 保存股票基本信息
     * @param stockBasic 股票基本信息实体
     * @return 保存结果
     */
    boolean saveStockBasic(StockBasic stockBasic);
    
    /**
     * 保存股票行情数据
     * @param stockQuote 股票行情数据实体
     * @return 保存结果
     */
    boolean saveStockQuote(StockQuote stockQuote);
}