package com.stock.controller;

import com.stock.entity.ModelInfo;
import com.stock.service.ModelInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 模型管理控制器
 */
@RestController
@RequestMapping("/model")
public class ModelController {
    
    @Autowired
    private ModelInfoService modelInfoService;
    
    /**
     * 上传模型
     * @param file 模型文件
     * @param modelInfo 模型信息
     * @return 上传结果
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadModel(@RequestParam("file") MultipartFile file, ModelInfo modelInfo) {
        try {
            // 调用服务上传模型
            boolean success = modelInfoService.uploadModel(file, modelInfo);
            
            if (!success) {
                // 上传失败
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("code", "400");
                errorResponse.put("message", "模型上传失败");
                return ResponseEntity.status(400).body(errorResponse);
            }
            
            // 上传成功
            Map<String, String> successResponse = new HashMap<>();
            successResponse.put("code", "200");
            successResponse.put("message", "模型上传成功");
            return ResponseEntity.ok(successResponse);
        } catch (Exception e) {
            e.printStackTrace();
            // 上传失败
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("code", "500");
            errorResponse.put("message", "模型上传失败：" + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
    
    /**
     * 部署模型
     * @param modelId 模型ID
     * @return 部署结果
     */
    @PostMapping("/deploy/{modelId}")
    public ResponseEntity<?> deployModel(@PathVariable Long modelId) {
        // 调用服务部署模型
        boolean success = modelInfoService.deployModel(modelId);
        
        if (!success) {
            // 部署失败
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("code", "400");
            errorResponse.put("message", "模型部署失败");
            return ResponseEntity.status(400).body(errorResponse);
        }
        
        // 部署成功
        Map<String, String> successResponse = new HashMap<>();
        successResponse.put("code", "200");
        successResponse.put("message", "模型部署成功");
        return ResponseEntity.ok(successResponse);
    }
    
    /**
     * 下架模型
     * @param modelId 模型ID
     * @return 下架结果
     */
    @PostMapping("/undeploy/{modelId}")
    public ResponseEntity<?> undeployModel(@PathVariable Long modelId) {
        // 调用服务下架模型
        boolean success = modelInfoService.undeployModel(modelId);
        
        if (!success) {
            // 下架失败
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("code", "400");
            errorResponse.put("message", "模型下架失败");
            return ResponseEntity.status(400).body(errorResponse);
        }
        
        // 下架成功
        Map<String, String> successResponse = new HashMap<>();
        successResponse.put("code", "200");
        successResponse.put("message", "模型下架成功");
        return ResponseEntity.ok(successResponse);
    }
    
    /**
     * 获取模型列表
     * @param modelType 模型类型
     * @param status 模型状态
     * @param page 页码
     * @param pageSize 每页数量
     * @return 模型列表
     */
    @GetMapping("/list")
    public ResponseEntity<?> getModelList(
            @RequestParam(required = false) String modelType,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        // 调用服务获取模型列表
        List<ModelInfo> modelList = modelInfoService.getModelList(modelType, status, page, pageSize);
        
        // 返回模型列表
        Map<String, Object> response = new HashMap<>();
        response.put("code", "200");
        response.put("message", "获取模型列表成功");
        response.put("data", modelList);
        response.put("page", page);
        response.put("pageSize", pageSize);
        return ResponseEntity.ok(response);
    }
    
    /**
     * 删除模型
     * @param modelId 模型ID
     * @return 删除结果
     */
    @DeleteMapping("/{modelId}")
    public ResponseEntity<?> deleteModel(@PathVariable Long modelId) {
        // 调用服务删除模型
        boolean success = modelInfoService.deleteModel(modelId);
        
        if (!success) {
            // 删除失败
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("code", "400");
            errorResponse.put("message", "模型删除失败");
            return ResponseEntity.status(400).body(errorResponse);
        }
        
        // 删除成功
        Map<String, String> successResponse = new HashMap<>();
        successResponse.put("code", "200");
        successResponse.put("message", "模型删除成功");
        return ResponseEntity.ok(successResponse);
    }
    
    /**
     * 获取模型详情
     * @param modelId 模型ID
     * @return 模型详情
     */
    @GetMapping("/{modelId}")
    public ResponseEntity<?> getModelDetail(@PathVariable Long modelId) {
        // 查询模型信息
        ModelInfo modelInfo = modelInfoService.getById(modelId);
        
        if (modelInfo == null) {
            // 模型不存在
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("code", "404");
            errorResponse.put("message", "模型不存在");
            return ResponseEntity.status(404).body(errorResponse);
        }
        
        // 返回模型详情
        Map<String, Object> response = new HashMap<>();
        response.put("code", "200");
        response.put("message", "获取模型详情成功");
        response.put("data", modelInfo);
        return ResponseEntity.ok(response);
    }
}