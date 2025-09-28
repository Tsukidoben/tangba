package com.agentinfo.controller;

import com.agentinfo.entity.Agent;
import com.agentinfo.repository.AgentRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/agents")
@CrossOrigin(origins = "*", allowCredentials = "false")
public class AgentController {

    private final AgentRepository repo;

    public AgentController(AgentRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public Page<Agent> getAll(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size) {
        return repo.findAll(PageRequest.of(page, size));
    }

    @PostMapping
    public Agent create(@RequestBody Agent agent) {
        return repo.save(agent);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Collections.singletonMap("msg", "该代理不存在"));
        }
        repo.deleteById(id);
        return ResponseEntity.ok(Collections.singletonMap("msg", "删除成功"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAgent(@PathVariable Long id, @RequestBody Agent agent) {
        Agent existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Agent not found with id " + id));
        BeanUtils.copyProperties(agent, existing);
        repo.save(existing);
        return ResponseEntity.ok().body(Collections.singletonMap("msg", "更新成功"));
    }
    
    @PutMapping("/{id}/renew")
    public ResponseEntity<?> renewAgent(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        Agent existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Agent not found with id " + id));
        
        // 记录接收到的数据用于调试
        System.out.println("Received payload for renew: " + payload);
        
        // 获取前端传递的过期日期，如果没有则默认为一年后
        String expireDateStr = (String) payload.get("expireDate");
        LocalDate newExpireDate;
        if (expireDateStr != null && !expireDateStr.isEmpty()) {
            try {
                // 处理可能的日期格式问题
                newExpireDate = LocalDate.parse(expireDateStr);
            } catch (Exception e) {
                System.out.println("Error parsing date: " + expireDateStr + ", using default date");
                newExpireDate = LocalDate.now().plusYears(1);
            }
        } else {
            newExpireDate = LocalDate.now().plusYears(1);
        }
        
        System.out.println("Setting expire date to: " + newExpireDate);
        
        // 更新签约日期为今天，过期日期为指定日期
        existing.setSignDate(LocalDate.now());
        existing.setExpireDate(newExpireDate);
        // 设置到期提醒日期为到期前30天
        existing.setExpiryReminderDate(newExpireDate.minusDays(30));
        
        repo.save(existing);
        return ResponseEntity.ok().body(Collections.singletonMap("msg", "续签成功"));
    }
}
