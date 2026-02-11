package com.stock.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.stock.entity.ModelPrediction;

import java.util.List;

/**
 * 模型预测结果服务接口
 */
public interface ModelPredictionService extends IService<ModelPrediction> {
    
    /**
     * 获取股票预测结果列表
     * @param stockCode 股票代码
     * @param modelId 模型ID
     * @param page 页码
     * @param pageSize 每页数量
     * @return 预测结果列表
     */
    List<ModelPrediction> getPredictionList(String stockCode, Long modelId, int page, int pageSize);
    
    /**
     * 保存预测结果
     * @param prediction 预测结果实体
     * @return 保存结果
     */
    boolean savePrediction(ModelPrediction prediction);
    
    /**
     * 批量保存预测结果
     * @param predictions 预测结果列表
     * @return 保存结果
     */
    boolean saveBatchPredictions(List<ModelPrediction> predictions);
}