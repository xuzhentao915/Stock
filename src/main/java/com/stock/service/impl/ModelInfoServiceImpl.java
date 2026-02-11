package com.stock.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page; 
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stock.entity.ModelInfo;
import com.stock.mapper.ModelInfoMapper;
import com.stock.service.ModelInfoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * 模型信息服务实现类
 */
@Service
public class ModelInfoServiceImpl extends ServiceImpl<ModelInfoMapper, ModelInfo> implements ModelInfoService {
    
    // 模型文件存储路径，从配置文件中读取
    @Value("${model.file.path:/opt/stock/models}")
    private String modelFilePath;
    
    @Override
    public boolean uploadModel(MultipartFile file, ModelInfo modelInfo) {
        try {
            // 创建模型文件存储目录
            File uploadDir = new File(modelFilePath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            
            // 生成模型文件保存路径
            String fileName = file.getOriginalFilename();
            String fileExt = fileName != null ? fileName.substring(fileName.lastIndexOf(".") + 1) : "model";
            String savedFileName = modelInfo.getModelName() + "_" + System.currentTimeMillis() + "." + fileExt;
            String filePath = modelFilePath + File.separator + savedFileName;
            
            // 保存模型文件
            File dest = new File(filePath);
            file.transferTo(dest);
            
            // 设置模型信息
            modelInfo.setFilePath(filePath);
            modelInfo.setStatus(0); // 初始状态为未部署
            modelInfo.setCreateTime(new Date());
            modelInfo.setUpdateTime(new Date());
            
            // 保存模型信息到数据库
            return save(modelInfo);
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean deployModel(Long modelId) {
        // 查询模型信息
        ModelInfo modelInfo = getById(modelId);
        if (modelInfo == null) {
            return false;
        }
        
        // 检查模型文件是否存在
        File modelFile = new File(modelInfo.getFilePath());
        if (!modelFile.exists()) {
            return false;
        }
        
        // 更新模型状态为已部署
        modelInfo.setStatus(1);
        modelInfo.setUpdateTime(new Date());
        
        // 保存更新后的模型信息
        return updateById(modelInfo);
    }
    
    @Override
    public boolean undeployModel(Long modelId) {
        // 查询模型信息
        ModelInfo modelInfo = getById(modelId);
        if (modelInfo == null) {
            return false;
        }
        
        // 更新模型状态为已下架
        modelInfo.setStatus(2);
        modelInfo.setUpdateTime(new Date());
        
        // 保存更新后的模型信息
        return updateById(modelInfo);
    }
    
    @Override
    public List<ModelInfo> getModelList(String modelType, Integer status, int page, int pageSize) {
        // 创建查询条件
        QueryWrapper<ModelInfo> queryWrapper = new QueryWrapper<>();
        
        // 按模型类型筛选
        if (modelType != null && !modelType.isEmpty()) {
            queryWrapper.eq("model_type", modelType);
        }
        
        // 按状态筛选
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        // 按创建时间降序排序
        queryWrapper.orderByDesc("create_time");
        
        // 分页查询
        Page<ModelInfo> modelPage = new Page<>(page, pageSize);
        page(modelPage, queryWrapper);
        
        // 返回模型列表
        return modelPage.getRecords();
    }
    
    @Override
    public boolean deleteModel(Long modelId) {
        // 查询模型信息
        ModelInfo modelInfo = getById(modelId);
        if (modelInfo == null) {
            return false;
        }
        
        // 删除模型文件
        File modelFile = new File(modelInfo.getFilePath());
        if (modelFile.exists()) {
            modelFile.delete();
        }
        
        // 删除模型信息
        return removeById(modelId);
    }
}