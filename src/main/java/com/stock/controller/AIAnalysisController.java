package com.stock.controller;

import com.stock.entity.ModelPrediction;
import com.stock.service.AIAnalysisService;
import com.stock.service.ModelPredictionService;
import com.stock.utils.ApiResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI分析控制器
 */
@RestController
@RequestMapping("/ai")
public class AIAnalysisController {

    @Autowired
    private AIAnalysisService aiAnalysisService;

    @Autowired
    private ModelPredictionService modelPredictionService;

    /**
     * 预测股票
     * 
     * @param stockCode 股票代码
     * @param modelId   模型ID
     * @return 预测结果
     */
    @GetMapping("/predict/{stockCode}/{modelId}")
    public ApiResult<?> predictStock(@PathVariable String stockCode, @PathVariable Long modelId) {
        ModelPrediction prediction = aiAnalysisService.predictStock(stockCode, modelId);

        if (prediction == null) {
            return ApiResult.error("股票预测失败");
        }

        return ApiResult.success("股票预测成功", prediction);
    }

    /**
     * 批量预测股票
     * 
     * @param request 请求体，包含股票代码列表和模型ID
     * @return 预测结果列表
     */
    @SuppressWarnings("unchecked")
    @PostMapping("/batch-predict")
    public ApiResult<List<ModelPrediction>> batchPredictStocks(@RequestBody Map<String, Object> request) {
        List<String> stockCodes = (List<String>) request.get("stockCodes");
        Long modelId = Long.valueOf(request.get("modelId").toString());

        List<ModelPrediction> predictions = aiAnalysisService.batchPredictStocks(stockCodes, modelId);

        return ApiResult.success("批量股票预测成功", predictions);
    }

    /**
     * 加载模型
     * 
     * @param modelId 模型ID
     * @return 加载结果
     */
    @PostMapping("/load-model/{modelId}")
    public ApiResult<Void> loadModel(@PathVariable Long modelId) {
        boolean success = aiAnalysisService.loadModel(modelId);

        if (!success) {
            return ApiResult.error("模型加载失败");
        }

        return ApiResult.success("模型加载成功", null);
    }

    /**
     * 卸载模型
     * 
     * @param modelId 模型ID
     * @return 卸载结果
     */
    @PostMapping("/unload-model/{modelId}")
    public ApiResult<Void> unloadModel(@PathVariable Long modelId) {
        boolean success = aiAnalysisService.unloadModel(modelId);

        if (!success) {
            return ApiResult.error("模型卸载失败");
        }

        return ApiResult.success("模型卸载成功", null);
    }

    /**
     * 获取模型状态
     * 
     * @param modelId 模型ID
     * @return 模型状态
     */
    @GetMapping("/model-status/{modelId}")
    public ApiResult<Map<String, Object>> getModelStatus(@PathVariable Long modelId) {
        int status = aiAnalysisService.getModelStatus(modelId);

        Map<String, Object> data = new HashMap<>();
        data.put("status", status);

        return ApiResult.success("获取模型状态成功", data);
    }

    /**
     * 获取预测结果列表
     * 
     * @param stockCode 股票代码
     * @param modelId   模型ID
     * @param page      页码
     * @param pageSize  每页数量
     * @return 预测结果列表
     */
    @GetMapping("/predictions")
    public ApiResult<Map<String, Object>> getPredictionList(
            @RequestParam(required = false) String stockCode,
            @RequestParam(required = false) Long modelId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        List<ModelPrediction> predictions = modelPredictionService.getPredictionList(stockCode, modelId, page,
                pageSize);

        Map<String, Object> data = new HashMap<>();
        data.put("list", predictions);
        data.put("page", page);
        data.put("pageSize", pageSize);

        return ApiResult.success("获取预测结果列表成功", data);
    }
}