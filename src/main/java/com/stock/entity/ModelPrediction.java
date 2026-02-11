package com.stock.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 模型预测结果实体类
 */
@Data
@TableName("model_prediction")
public class ModelPrediction implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 模型ID
     */
    private Long modelId;

    /**
     * 股票代码
     */
    private String stockCode;

    /**
     * 预测时间
     */
    private Date predictionTime;

    /**
     * 预测日期
     */
    private Date predictionDate;

    /**
     * 预测值
     */
    private BigDecimal predictionValue;

    /**
     * 置信度
     */
    private BigDecimal confidence;

    /**
     * 预测结果描述
     */
    private String predictionResult;

    /**
     * 创建时间
     */
    private Date createTime;
}