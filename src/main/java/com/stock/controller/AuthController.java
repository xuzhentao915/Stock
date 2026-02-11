package com.stock.controller;

import com.stock.entity.User;
import com.stock.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 用户登录
     * @param loginRequest 登录请求
     * @return 登录结果
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        
        // 调用登录服务
        String token = userService.login(username, password);
        
        if (token == null) {
            // 登录失败
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("code", "401");
            errorResponse.put("message", "用户名或密码错误");
            return ResponseEntity.status(401).body(errorResponse);
        }
        
        // 登录成功，返回令牌
        Map<String, String> successResponse = new HashMap<>();
        successResponse.put("code", "200");
        successResponse.put("message", "登录成功");
        successResponse.put("token", token);
        return ResponseEntity.ok(successResponse);
    }
    
    /**
     * 用户注册
     * @param user 用户信息
     * @return 注册结果
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        // 调用注册服务
        boolean success = userService.register(user);
        
        if (!success) {
            // 注册失败
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("code", "400");
            errorResponse.put("message", "用户名已存在");
            return ResponseEntity.status(400).body(errorResponse);
        }
        
        // 注册成功
        Map<String, String> successResponse = new HashMap<>();
        successResponse.put("code", "200");
        successResponse.put("message", "注册成功");
        return ResponseEntity.ok(successResponse);
    }
}