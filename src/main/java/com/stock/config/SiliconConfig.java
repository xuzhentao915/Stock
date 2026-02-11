package com.stock.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * 硅基流动API配置类
 */
@Configuration
public class SiliconConfig {
    
    // API密钥，从配置文件中读取
    @Value("${silicon.api.key}")
    private String apiKey;
    
    // API密钥，从配置文件中读取
    @Value("${silicon.api.secret}")
    private String apiSecret;
    
    // API基础URL，从配置文件中读取
    @Value("${silicon.api.base-url}")
    private String baseUrl;
    
    // Getter方法
    public String getApiKey() {
        return apiKey;
    }
    
    public String getApiSecret() {
        return apiSecret;
    }
    
    public String getBaseUrl() {
        return baseUrl;
    }
}