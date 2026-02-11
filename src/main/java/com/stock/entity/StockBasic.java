package com.stock.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 股票基本信息实体类
 */
@Data
@TableName("stock_basic")
public class StockBasic implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 股票代码
     */
    private String stockCode;

    /**
     * 股票名称
     */
    private String stockName;

    /**
     * 市场（上证、深证、创业板等）
     */
    private String market;

    /**
     * 所属行业
     */
    private String industry;

    /**
     * 上市日期
     */
    private Date listDate;

    /**
     * 状态（0:正常, 1:停牌, 2:退市）
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}