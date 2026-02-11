package com.stock.controller;

import com.stock.entity.StockQuote;
import com.stock.service.StockQuoteService;
import com.stock.utils.ApiResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 股票数据控制器
 */
@RestController
@RequestMapping("/stock")
public class StockController {

    @Autowired
    private StockQuoteService stockQuoteService;

    /**
     * 获取股票列表
     */
    @GetMapping("/list")
    public ApiResult<Map<String, Object>> getStockList(
            @RequestParam(required = false) String market,
            @RequestParam(required = false) String searchQuery,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {

        List<StockQuote> list = stockQuoteService.list();

        // 如果数据库为空，初始化一些测试数据（仅开发环境）
        if (list.isEmpty()) {
            initMockData();
            list = stockQuoteService.list();
        }

        // 转换为前端需要的格式
        List<Map<String, Object>> data = list.stream().map(quote -> {
            Map<String, Object> map = new HashMap<>();
            map.put("code", quote.getStockCode());
            map.put("name", "股票" + quote.getStockCode());
            map.put("price", quote.getClosePrice());
            map.put("open", quote.getOpenPrice());
            map.put("high", quote.getHighPrice());
            map.put("low", quote.getLowPrice());
            map.put("volume", quote.getVolume());
            map.put("amount", quote.getAmount());
            map.put("updateTime", quote.getTradeDate());

            // 计算涨跌
            if (quote.getOpenPrice() != null && quote.getClosePrice() != null) {
                double open = quote.getOpenPrice().doubleValue();
                double close = quote.getClosePrice().doubleValue();
                map.put("change", close - open);
                map.put("changePercent", open != 0 ? (close - open) / open * 100 : 0);
            } else {
                map.put("change", 0);
                map.put("changePercent", 0);
            }

            return map;
        }).toList();

        Map<String, Object> result = new HashMap<>();
        result.put("list", data);
        result.put("total", data.size());

        return ApiResult.success(result);
    }

    private void initMockData() {
        for (int i = 0; i < 5; i++) {
            StockQuote q = new StockQuote();
            q.setStockCode("60000" + i);
            q.setTradeDate(new java.util.Date());
            q.setOpenPrice(java.math.BigDecimal.valueOf(100 + i));
            q.setClosePrice(java.math.BigDecimal.valueOf(102 + i));
            q.setHighPrice(java.math.BigDecimal.valueOf(105 + i));
            q.setLowPrice(java.math.BigDecimal.valueOf(98 + i));
            q.setVolume(10000L * (i + 1));
            q.setAmount(java.math.BigDecimal.valueOf(1000000 * (i + 1)));
            q.setCreateTime(new java.util.Date());
            stockQuoteService.save(q);
        }
    }

    /**
     * 获取股票详情
     */
    @GetMapping("/{code}")
    public ApiResult<StockQuote> getStockDetail(@PathVariable String code) {
        // TODO: 实现按股票代码查询
        return ApiResult.success(null);
    }

    /**
     * 刷新数据 (手动触发采集)
     */
    @PostMapping("/refresh")
    public ApiResult<Void> refreshStockData() {
        // TODO: 实现数据采集服务调用
        return ApiResult.success("Refresh task started", null);
    }
}
