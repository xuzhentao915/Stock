package com.stock.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stock.entity.StockBasic;
import com.stock.entity.StockQuote;
import com.stock.service.StockBasicService;
import com.stock.service.StockDataProcessingService;
import com.stock.service.StockQuoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 股票数据处理服务实现类
 */
@Service
public class StockDataProcessingServiceImpl implements StockDataProcessingService {
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private StockBasicService stockBasicService;
    
    @Autowired
    private StockQuoteService stockQuoteService;
    
    // 日期格式化
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    private SimpleDateFormat datetimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    
    @Override
    public StockBasic processStockBasicData(String jsonData) {
        try {
            // 解析JSON数据
            JsonNode rootNode = objectMapper.readTree(jsonData);
            JsonNode dataNode = rootNode.get("data");
            
            if (dataNode == null || dataNode.isNull()) {
                return null;
            }
            
            // 创建股票基本信息实体
            StockBasic stockBasic = new StockBasic();
            stockBasic.setStockCode(dataNode.get("symbol").asText());
            stockBasic.setStockName(dataNode.get("name").asText());
            stockBasic.setMarket(dataNode.get("market").asText());
            stockBasic.setIndustry(dataNode.get("industry").asText());
            
            // 处理上市日期
            if (dataNode.has("list_date") && !dataNode.get("list_date").isNull()) {
                stockBasic.setListDate(dateFormat.parse(dataNode.get("list_date").asText()));
            }
            
            stockBasic.setStatus(1); // 默认正常状态
            stockBasic.setCreateTime(new Date());
            stockBasic.setUpdateTime(new Date());
            
            return stockBasic;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    @Override
    public StockQuote processStockQuoteData(String jsonData) {
        try {
            // 解析JSON数据
            JsonNode rootNode = objectMapper.readTree(jsonData);
            JsonNode dataNode = rootNode.get("data");
            
            if (dataNode == null || dataNode.isNull()) {
                return null;
            }
            
            // 创建股票行情实体
            StockQuote stockQuote = new StockQuote();
            stockQuote.setStockCode(dataNode.get("symbol").asText());
            stockQuote.setTradeDate(new Date()); // 实时行情，使用当前时间
            
            // 处理价格数据
            if (dataNode.has("open") && !dataNode.get("open").isNull()) {
                stockQuote.setOpenPrice(new BigDecimal(dataNode.get("open").asText()));
            }
            if (dataNode.has("high") && !dataNode.get("high").isNull()) {
                stockQuote.setHighPrice(new BigDecimal(dataNode.get("high").asText()));
            }
            if (dataNode.has("low") && !dataNode.get("low").isNull()) {
                stockQuote.setLowPrice(new BigDecimal(dataNode.get("low").asText()));
            }
            if (dataNode.has("price") && !dataNode.get("price").isNull()) {
                stockQuote.setClosePrice(new BigDecimal(dataNode.get("price").asText()));
            }
            
            // 处理成交量和成交额
            if (dataNode.has("volume") && !dataNode.get("volume").isNull()) {
                stockQuote.setVolume(dataNode.get("volume").asLong());
            }
            if (dataNode.has("amount") && !dataNode.get("amount").isNull()) {
                stockQuote.setAmount(new BigDecimal(dataNode.get("amount").asText()));
            }
            
            stockQuote.setCreateTime(new Date());
            
            return stockQuote;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    @Override
    public int processHistoricalKlineData(String jsonData, String stockCode) {
        try {
            // 解析JSON数据
            JsonNode rootNode = objectMapper.readTree(jsonData);
            JsonNode dataNode = rootNode.get("data");
            
            if (dataNode == null || dataNode.isNull() || !dataNode.isArray()) {
                return 0;
            }
            
            // 创建股票行情列表
            List<StockQuote> stockQuoteList = new ArrayList<>();
            
            // 遍历历史数据
            for (JsonNode node : dataNode) {
                // 创建股票行情实体
                StockQuote stockQuote = new StockQuote();
                stockQuote.setStockCode(stockCode);
                
                // 处理交易日期
                if (node.has("date") && !node.get("date").isNull()) {
                    try {
                        stockQuote.setTradeDate(datetimeFormat.parse(node.get("date").asText() + " 15:00:00"));
                    } catch (ParseException e) {
                        // 如果解析失败，尝试使用日期格式
                        stockQuote.setTradeDate(dateFormat.parse(node.get("date").asText()));
                    }
                }
                
                // 处理价格数据
                if (node.has("open") && !node.get("open").isNull()) {
                    stockQuote.setOpenPrice(new BigDecimal(node.get("open").asText()));
                }
                if (node.has("high") && !node.get("high").isNull()) {
                    stockQuote.setHighPrice(new BigDecimal(node.get("high").asText()));
                }
                if (node.has("low") && !node.get("low").isNull()) {
                    stockQuote.setLowPrice(new BigDecimal(node.get("low").asText()));
                }
                if (node.has("close") && !node.get("close").isNull()) {
                    stockQuote.setClosePrice(new BigDecimal(node.get("close").asText()));
                }
                
                // 处理成交量和成交额
                if (node.has("volume") && !node.get("volume").isNull()) {
                    stockQuote.setVolume(node.get("volume").asLong());
                }
                if (node.has("amount") && !node.get("amount").isNull()) {
                    stockQuote.setAmount(new BigDecimal(node.get("amount").asText()));
                }
                
                stockQuote.setCreateTime(new Date());
                
                stockQuoteList.add(stockQuote);
            }
            
            // 批量保存数据
            if (!stockQuoteList.isEmpty()) {
                stockQuoteService.saveBatch(stockQuoteList);
            }
            
            return stockQuoteList.size();
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
    
    @Override
    public boolean saveStockBasic(StockBasic stockBasic) {
        if (stockBasic == null) {
            return false;
        }
        
        // 保存或更新股票基本信息
        return stockBasicService.saveOrUpdate(stockBasic);
    }
    
    @Override
    public boolean saveStockQuote(StockQuote stockQuote) {
        if (stockQuote == null) {
            return false;
        }
        
        // 保存股票行情数据
        return stockQuoteService.save(stockQuote);
    }
}