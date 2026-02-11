package com.stock.service;

import com.stock.entity.ModelPrediction;

import java.util.List;

/**
 * AI分析服务接口
 */
public interface AIAnalysisService {
    
    /**
     * 使用指定模型对股票进行预测
     * @param stockCode 股票代码
     * @param modelId 模型ID
     * @return 预测结果
     */
    ModelPrediction predictStock(String stockCode, Long modelId);
    
    /**
     * 批量预测股票
     * @param stockCodes 股票代码列表
     * @param modelId 模型ID
     * @return 预测结果列表
     */
    List<ModelPrediction> batchPredictStocks(List<String> stockCodes, Long modelId);
    
    /**
     * 加载模型
     * @param modelId 模型ID
     * @return 加载结果
     */
    boolean loadModel(Long modelId);
    
    /**
     * 卸载模型
     * @param modelId 模型ID
     * @return 卸载结果
     */
    boolean unloadModel(Long modelId);
    
    /**
     * 获取模型状态
     * @param modelId 模型ID
     * @return 模型状态（0:未加载, 1:已加载）
     */
    int getModelStatus(Long modelId);
}