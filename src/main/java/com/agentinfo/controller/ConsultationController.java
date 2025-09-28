package com.agentinfo.controller;

import com.agentinfo.entity.Consultation;
import com.agentinfo.entity.User;
import com.agentinfo.repository.UserRepository;
import com.agentinfo.service.ConsultationService;
import com.agentinfo.util.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/consultations")
public class ConsultationController {
    
    private final ConsultationService consultationService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    
    public ConsultationController(ConsultationService consultationService, JwtUtil jwtUtil, UserRepository userRepository) {
        this.consultationService = consultationService;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }
    
    /**
     * 获取当前用户相关的所有咨询消息
     */
    @GetMapping
    public ResponseEntity<List<Consultation>> getConsultations(HttpServletRequest request) {
        UserInfo userInfo = getUserInfoFromToken(request);
        if (userInfo == null) {
            return ResponseEntity.status(401).build();
        }
        
        List<Consultation> consultations = consultationService.getUserConsultations(userInfo.userId, userInfo.role);
        return ResponseEntity.ok(consultations);
    }
    
    /**
     * 发送一条新的咨询消息
     */
    @PostMapping
    public ResponseEntity<?> sendConsultation(
            @RequestBody(required = false) Map<String, Object> payload,
            HttpServletRequest request) {
        
        UserInfo userInfo = getUserInfoFromToken(request);
        if (userInfo == null) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "身份验证失败或已过期"));
        }
        
        // 检查请求体是否为空
        if (payload == null) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "请求体不能为空"));
        }
        
        Object contentObj = payload.get("content");
        if (contentObj == null) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "内容不能为空"));
        }
        
        String content = contentObj.toString();
        if (content.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "内容不能为空"));
        }
        
        // 限制消息长度
        if (content.length() > 1000) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "消息内容过长，最多1000个字符"));
        }
        
        // 获取接收者ID（可选）
        Long receiverId = null;
        Object receiverObj = payload.get("receiver");
        if (receiverObj != null) {
            if (receiverObj instanceof Number) {
                receiverId = ((Number) receiverObj).longValue();
            } else if (receiverObj instanceof String) {
                try {
                    receiverId = Long.parseLong((String) receiverObj);
                } catch (NumberFormatException e) {
                    return ResponseEntity.badRequest().body(Collections.singletonMap("error", "接收者ID格式不正确"));
                }
            } else {
                return ResponseEntity.badRequest().body(Collections.singletonMap("error", "接收者ID格式不正确"));
            }
        }
        
        // 对于管理员用户，必须指定接收者
        if ("ADMIN".equals(userInfo.role) && receiverId == null) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "管理员发送消息必须指定接收者"));
        }
        
        try {
            Consultation consultation = consultationService.sendConsultation(
                userInfo.userId, userInfo.role, content, receiverId);
            return ResponseEntity.ok(consultation);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Collections.singletonMap("error", "发送消息失败: " + e.getMessage()));
        }
    }
    
    /**
     * 将指定的消息标记为已读
     */
    @PutMapping("/mark-as-read")
    public ResponseEntity<Map<String, Object>> markAsRead(
            @RequestBody Map<String, List<Long>> payload,
            HttpServletRequest request) {
        
        UserInfo userInfo = getUserInfoFromToken(request);
        if (userInfo == null) {
            return ResponseEntity.status(401).build();
        }
        
        List<Long> messageIds = payload.get("messageIds");
        if (messageIds != null && !messageIds.isEmpty()) {
            consultationService.markAsRead(messageIds, userInfo.userId);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        return ResponseEntity.ok(response);
    }
    
    /**
     * 获取未读消息数量
     */
    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Object>> getUnreadCount(HttpServletRequest request) {
        UserInfo userInfo = getUserInfoFromToken(request);
        if (userInfo == null) {
            return ResponseEntity.status(401).build();
        }
        
        long count = consultationService.getUnreadCount(userInfo.userId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }
    
    /**
     * 从请求头中提取用户信息（ID和角色）
     */
    private UserInfo getUserInfoFromToken(HttpServletRequest request) {
        try {
            String header = request.getHeader("Authorization");
            if (header != null && header.startsWith("Bearer ")) {
                String token = header.substring(7);
                if (jwtUtil.validate(token)) {
                    String username = jwtUtil.extractUsername(token);
                    String role = jwtUtil.extractRole(token);
                    User user = userRepository.findByUsername(username);
                    if (user != null) {
                        return new UserInfo(user.getId(), role);
                    }
                }
            }
        } catch (Exception e) {
            // Token解析失败
        }
        return null;
    }
    
    /**
     * 用户信息内部类
     */
    private static class UserInfo {
        final Long userId;
        final String role;
        
        UserInfo(Long userId, String role) {
            this.userId = userId;
            this.role = role;
        }
    }
}
