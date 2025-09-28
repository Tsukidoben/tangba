package com.agentinfo.controller;

import com.agentinfo.entity.AgentApplication;
import com.agentinfo.entity.Goods;
import com.agentinfo.entity.User;
import com.agentinfo.repository.AgentApplicationRepository;
import com.agentinfo.repository.GoodsRepository;
import com.agentinfo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ProductApplicationController {

    @Autowired
    private AgentApplicationRepository agentApplicationRepository;
    
    @Autowired
    private GoodsRepository goodsRepository;
    
    @Autowired
    private UserRepository userRepository;

    // 提交代理申请
    @PostMapping("/applications")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<AgentApplication> submitApplication(@RequestBody AgentApplication application, 
                                                              HttpServletRequest request) {
        // 从JWT token中获取用户信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 如果前端没有填写申请人姓名，则使用登录用户名
        if (application.getApplicantName() == null || application.getApplicantName().isEmpty()) {
            application.setApplicantName(username);
        }
        
        // 设置申请时间
        application.setApplyTime(LocalDateTime.now());
        application.setCreateTime(LocalDateTime.now());
        
        AgentApplication savedApplication = agentApplicationRepository.save(application);
        return ResponseEntity.ok(savedApplication);
    }

    // 获取当前用户的申请记录
    @GetMapping("/applications/my")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<AgentApplication>> getMyApplications(HttpServletRequest request) {
        // 从JWT token中获取用户信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 根据用户名查找申请记录
        List<AgentApplication> applications = agentApplicationRepository.findByApplicantName(username);
        return ResponseEntity.ok(applications);
    }
    
    // 上传商品图片
    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) {
        Map<String, String> response = new HashMap<>();
        try {
            // 检查文件是否为空
            if (file.isEmpty()) {
                response.put("error", "文件不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 检查文件大小 (最大5MB)
            long maxSize = 5 * 1024 * 1024;
            if (file.getSize() > maxSize) {
                response.put("error", "文件大小不能超过5MB");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 检查文件类型
            String contentType = file.getContentType();
            if (contentType == null || (!contentType.startsWith("image/jpeg") && 
                                        !contentType.startsWith("image/png") && 
                                        !contentType.startsWith("image/gif"))) {
                response.put("error", "只允许上传jpg、png、gif格式的图片");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 创建上传目录
            Path uploadPath = Paths.get("uploads");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                // 设置目录权限
                uploadPath.toFile().setReadable(true, false);
                uploadPath.toFile().setWritable(true, false);
            }
            
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID().toString() + fileExtension;
            Path filePath = uploadPath.resolve(fileName);
            
            // 保存文件
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            // 设置文件权限
            filePath.toFile().setReadable(true, false);
            
            // 返回文件URL
            String fileUrl = "/uploads/" + fileName;
            response.put("url", fileUrl);
            response.put("message", "文件上传成功");
            
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            response.put("error", "文件上传失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

}
