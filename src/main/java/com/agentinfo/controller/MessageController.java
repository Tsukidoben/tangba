package com.agentinfo.controller;

import com.agentinfo.entity.Message;
import com.agentinfo.service.MessageService;
import com.agentinfo.util.JwtUtil;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;
    private final JwtUtil jwtUtil;

    public MessageController(MessageService messageService, JwtUtil jwtUtil) {
        this.messageService = messageService;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping
    public Map<String, Object> getMessages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type,
            HttpServletRequest request) {

        // 验证JWT token
        String token = extractTokenFromRequest(request);
        if (token == null || !jwtUtil.validate(token)) {
            throw new RuntimeException("无效的认证令牌");
        }

        Page<Message> messagePage = messageService.getMessages(page, size, type);

        Map<String, Object> response = new HashMap<>();
        response.put("content", messagePage.getContent());
        response.put("totalElements", messagePage.getTotalElements());
        return response;
    }

    private String extractTokenFromRequest(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
