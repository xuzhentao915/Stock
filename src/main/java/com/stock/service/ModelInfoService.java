package com.stock.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.stock.entity.ModelInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 模型信息服务接口
 */
public interface ModelInfoService extends IService<ModelInfo> {
    
    /**
     * 上传模型文件
     * @param file 模型文件
     * @param modelInfo 模型信息
     * @return 保存结果
     */
    boolean uploadModel(MultipartFile file, ModelInfo modelInfo);
    
    /**
     * 部署模型
     * @param modelId 模型ID
     * @return 部署结果
     */
    boolean deployModel(Long modelId);
    
    /**
     * 下架模型
     * @param modelId 模型ID
     * @return 下架结果
     */
    boolean undeployModel(Long modelId);
    
    /**
     * 获取模型列表
     * @param modelType 模型类型
     * @param status 模型状态
     * @param page 页码
     * @param pageSize 每页数量
     * @return 模型列表
     */
    List<ModelInfo> getModelList(String modelType, Integer status, int page, int pageSize);
    
    /**
     * 删除模型
     * @param modelId 模型ID
     * @return 删除结果
     */
    boolean deleteModel(Long modelId);
}