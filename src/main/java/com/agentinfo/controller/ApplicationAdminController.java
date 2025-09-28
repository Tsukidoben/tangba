package com.agentinfo.controller;

import com.agentinfo.entity.Agent;
import com.agentinfo.entity.AgentApplication;
import com.agentinfo.entity.User;
import com.agentinfo.repository.AgentApplicationRepository;
import com.agentinfo.repository.AgentRepository;
import com.agentinfo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin
public class ApplicationAdminController {

    @Autowired
    private AgentApplicationRepository agentApplicationRepository;
    
    @Autowired
    private AgentRepository agentRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * 获取申请列表（支持分页、状态筛选和关键字搜索）
     */
    @GetMapping
    public ResponseEntity<Page<AgentApplication>> getApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "applyTime"));

        Page<AgentApplication> applications;
        if ((status == null || status.isEmpty()) && (keyword == null || keyword.isEmpty())) {
            // 无筛选条件，获取所有申请
            applications = agentApplicationRepository.findAll(pageable);
        } else if (status != null && !status.isEmpty() && (keyword == null || keyword.isEmpty())) {
            // 只按状态筛选
            applications = agentApplicationRepository.findByStatus(status, pageable);
        } else {
            // 按状态和关键字筛选
            applications = agentApplicationRepository.findByStatusAndKeyword(status, keyword, pageable);
        }

        return ResponseEntity.ok(applications);
    }

    /**
     * 通过申请
     */
    @PutMapping("/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveApplication(
            @PathVariable Long id,
            @RequestBody Map<String, String> payload) {

        Map<String, Object> response = new HashMap<>();

        try {
            Optional<AgentApplication> optionalApplication = agentApplicationRepository.findById(id);
            if (!optionalApplication.isPresent()) {
                response.put("success", false);
                response.put("message", "申请记录不存在");
                return ResponseEntity.badRequest().body(response);
            }

            AgentApplication application = optionalApplication.get();
            application.setStatus("APPROVED");
            application.setReply(payload.get("reply"));
            application.setUpdatedTime(LocalDateTime.now());

            agentApplicationRepository.save(application);

            // 当申请通过时，将申请人信息添加到代理管理中
            Agent agent = new Agent();
            // 使用申请中的申请人姓名，而不是"user"
            agent.setName(application.getApplicantName());
            // 设置性别和身份证号
            agent.setGender(application.getGender());
            agent.setIdCard(application.getIdCard());
            // 查找用户信息获取手机号
            User user = userRepository.findByUsername(application.getApplicantName());
            if (user != null && user.getMobile() != null) {
                agent.setPhone(user.getMobile());
            } else {
                // 如果找不到用户或手机号，则使用申请中的联系方式
                agent.setPhone(application.getContact());
            }
            agent.setSignDate(LocalDate.now());
            agent.setExpireDate(LocalDate.now().plusYears(1)); // 默认授权有效期为1年
            agentRepository.save(agent);

            response.put("success", true);
            response.put("message", "申请已通过");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "操作失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 拒绝申请
     */
    @PutMapping("/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectApplication(
            @PathVariable Long id,
            @RequestBody Map<String, String> payload) {

        Map<String, Object> response = new HashMap<>();

        try {
            Optional<AgentApplication> optionalApplication = agentApplicationRepository.findById(id);
            if (!optionalApplication.isPresent()) {
                response.put("success", false);
                response.put("message", "申请记录不存在");
                return ResponseEntity.badRequest().body(response);
            }

            AgentApplication application = optionalApplication.get();
            application.setStatus("REJECTED");
            application.setReply(payload.get("reply"));
            application.setUpdatedTime(LocalDateTime.now());

            agentApplicationRepository.save(application);

            response.put("success", true);
            response.put("message", "申请已拒绝");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "操作失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 获取申请详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<AgentApplication> getApplicationDetail(@PathVariable Long id) {
        Optional<AgentApplication> application = agentApplicationRepository.findById(id);
        if (application.isPresent()) {
            return ResponseEntity.ok(application.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
