package com.stock.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stock.entity.ModelPrediction;
import com.stock.mapper.ModelPredictionMapper;
import com.stock.service.ModelPredictionService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 模型预测结果服务实现类
 */
@Service
public class ModelPredictionServiceImpl extends ServiceImpl<ModelPredictionMapper, ModelPrediction> implements ModelPredictionService {
    
    @Override
    public List<ModelPrediction> getPredictionList(String stockCode, Long modelId, int page, int pageSize) {
        // 创建查询条件
        QueryWrapper<ModelPrediction> queryWrapper = new QueryWrapper<>();
        
        // 按股票代码筛选
        if (stockCode != null && !stockCode.isEmpty()) {
            queryWrapper.eq("stock_code", stockCode);
        }
        
        // 按模型ID筛选
        if (modelId != null) {
            queryWrapper.eq("model_id", modelId);
        }
        
        // 按预测时间降序排序
        queryWrapper.orderByDesc("prediction_time");
        
        // 分页查询
        Page<ModelPrediction> predictionPage = new Page<>(page, pageSize);
        page(predictionPage, queryWrapper);
        
        // 返回预测结果列表
        return predictionPage.getRecords();
    }
    
    @Override
    public boolean savePrediction(ModelPrediction prediction) {
        // 保存预测结果
        return save(prediction);
    }
    
    @Override
    public boolean saveBatchPredictions(List<ModelPrediction> predictions) {
        // 批量保存预测结果
        return saveBatch(predictions);
    }
}