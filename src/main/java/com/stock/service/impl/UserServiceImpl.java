package com.stock.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stock.entity.User;
import com.stock.mapper.UserMapper;
import com.stock.service.UserService;
import com.stock.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    
    @Override
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }
    
    @Override
    public String login(String username, String password) {
        // 根据用户名查询用户
        User user = findByUsername(username);
        if (user == null) {
            return null; // 用户不存在
        }
        
        // 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            return null; // 密码错误
        }
        
        // 生成JWT令牌
        return jwtUtil.generateToken(user.getUsername(), user.getRole());
    }
    
    @Override
    public boolean register(User user) {
        // 检查用户名是否已存在
        if (findByUsername(user.getUsername()) != null) {
            return false; // 用户名已存在
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // 设置默认角色和状态
        user.setRole("user"); // 默认普通用户
        user.setStatus(1); // 默认启用状态
        
        // 保存用户
        return save(user);
    }
}