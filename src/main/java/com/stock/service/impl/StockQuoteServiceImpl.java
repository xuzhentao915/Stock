package com.stock.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stock.entity.StockQuote;
import com.stock.mapper.StockQuoteMapper;
import com.stock.service.StockQuoteService;
import org.springframework.stereotype.Service;

/**
 * 股票行情数据服务实现类
 */
@Service
public class StockQuoteServiceImpl extends ServiceImpl<StockQuoteMapper, StockQuote> implements StockQuoteService {
}