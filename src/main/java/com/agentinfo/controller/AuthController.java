package com.agentinfo.controller;

import com.agentinfo.dto.UserDto;
import com.agentinfo.dto.RegisterRequest;
import com.agentinfo.entity.User;
import com.agentinfo.repository.UserRepository;
import com.agentinfo.service.UserService;
import com.agentinfo.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class AuthController {

    private final UserService userService;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody UserDto dto) {
        return userService.login(dto);
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody @Valid RegisterRequest request) {
        // 检查用户名是否已存在
        if (userRepository.findByUsername(request.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 检查手机号是否已存在
        if (userRepository.findByMobile(request.getMobile()).isPresent()) {
            throw new RuntimeException("手机号已被注册");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // 加密密码
        user.setMobile(request.getMobile());
        user.setRole("USER"); // 默认为普通用户
        user.setCreateTime(LocalDateTime.now());
        
        User savedUser = userRepository.save(user);

        // 签发 token
        String token = jwtUtil.generate(savedUser.getUsername(), savedUser.getRole());
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("role", savedUser.getRole());
        response.put("message", "注册成功");
        return response;
    }
}
