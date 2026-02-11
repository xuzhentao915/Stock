package com.stock.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stock.entity.StockBasic;
import com.stock.mapper.StockBasicMapper;
import com.stock.service.StockBasicService;
import org.springframework.stereotype.Service;

/**
 * 股票基本信息服务实现类
 */
@Service
public class StockBasicServiceImpl extends ServiceImpl<StockBasicMapper, StockBasic> implements StockBasicService {
}