package com.stock.utils;

import com.stock.config.SiliconConfig;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * 硅基流动API客户端
 */
@Component
public class SiliconApiClient {
    
    @Autowired
    private SiliconConfig siliconConfig;
    
    /**
     * 发送GET请求
     * @param path API路径
     * @param params 请求参数
     * @return API响应
     * @throws Exception 异常
     */
    public String doGet(String path, Map<String, String> params) throws Exception {
        // 构建请求URL
        URIBuilder uriBuilder = new URIBuilder(siliconConfig.getBaseUrl() + path);
        
        // 添加请求参数
        if (params != null && !params.isEmpty()) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                uriBuilder.addParameter(entry.getKey(), entry.getValue());
            }
        }
        
        // 生成签名
        String signature = generateSignature("GET", path, params);
        
        // 创建HTTP客户端和请求
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet(uriBuilder.build());
            
            // 设置请求头
            httpGet.addHeader("X-API-KEY", siliconConfig.getApiKey());
            httpGet.addHeader("X-SIGNATURE", signature);
            httpGet.addHeader("Content-Type", "application/json");
            
            // 发送请求并获取响应
            HttpResponse response = httpClient.execute(httpGet);
            HttpEntity entity = response.getEntity();
            
            // 处理响应
            if (entity != null) {
                return EntityUtils.toString(entity, StandardCharsets.UTF_8);
            }
            
            return null;
        }
    }
    
    /**
     * 发送POST请求
     * @param path API路径
     * @param requestBody 请求体
     * @return API响应
     * @throws Exception 异常
     */
    public String doPost(String path, String requestBody) throws Exception {
        // 构建请求URL
        URI uri = new URI(siliconConfig.getBaseUrl() + path);
        
        // 生成签名
        Map<String, String> params = new HashMap<>();
        String signature = generateSignature("POST", path, params);
        
        // 创建HTTP客户端和请求
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(uri);
            
            // 设置请求头
            httpPost.addHeader("X-API-KEY", siliconConfig.getApiKey());
            httpPost.addHeader("X-SIGNATURE", signature);
            httpPost.addHeader("Content-Type", "application/json");
            
            // 设置请求体
            if (requestBody != null) {
                StringEntity entity = new StringEntity(requestBody, ContentType.APPLICATION_JSON);
                httpPost.setEntity(entity);
            }
            
            // 发送请求并获取响应
            HttpResponse response = httpClient.execute(httpPost);
            HttpEntity responseEntity = response.getEntity();
            
            // 处理响应
            if (responseEntity != null) {
                return EntityUtils.toString(responseEntity, StandardCharsets.UTF_8);
            }
            
            return null;
        }
    }
    
    /**
     * 生成API签名
     * @param method 请求方法
     * @param path API路径
     * @param params 请求参数
     * @return 签名
     * @throws NoSuchAlgorithmException 异常
     */
    private String generateSignature(String method, String path, Map<String, String> params) throws NoSuchAlgorithmException {
        // 构建签名原始字符串
        StringBuilder sb = new StringBuilder();
        sb.append(method.toUpperCase()).append("|")
          .append(path).append("|");
        
        // 按照字母顺序排序参数
        if (params != null && !params.isEmpty()) {
            TreeMap<String, String> sortedParams = new TreeMap<>(params);
            for (Map.Entry<String, String> entry : sortedParams.entrySet()) {
                sb.append(entry.getKey()).append("=")
                  .append(entry.getValue()).append("&");
            }
            // 移除最后一个&符号
            sb.deleteCharAt(sb.length() - 1);
        }
        
        // 生成签名
        String signature = sb.toString() + "|" + siliconConfig.getApiSecret();
        
        // 使用SHA256进行哈希
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(signature.getBytes(StandardCharsets.UTF_8));
        
        // 转换为Base64编码
        return Base64.getEncoder().encodeToString(hash);
    }
}