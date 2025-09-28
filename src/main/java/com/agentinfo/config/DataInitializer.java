package com.agentinfo.config;

import com.agentinfo.entity.Goods;
import com.agentinfo.entity.User;
import com.agentinfo.repository.GoodsRepository;
import com.agentinfo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private GoodsRepository goodsRepository;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) throws Exception {
        
        // 初始化管理员用户
        if (userRepository.count() == 0) {
            User adminUser = new User();
            adminUser.setUsername("admin");
            adminUser.setPassword(passwordEncoder.encode("admin123")); // 加密密码
            adminUser.setRole("ADMIN");
            adminUser.setMobile("13800138000");
            adminUser.setCreateTime(LocalDateTime.now());
            userRepository.save(adminUser);
            
            User normalUser = new User();
            normalUser.setUsername("user");
            normalUser.setPassword(passwordEncoder.encode("user123")); // 加密密码
            normalUser.setRole("USER");
            normalUser.setMobile("13800138001");
            normalUser.setCreateTime(LocalDateTime.now());
            userRepository.save(normalUser);
        }
    }
}
