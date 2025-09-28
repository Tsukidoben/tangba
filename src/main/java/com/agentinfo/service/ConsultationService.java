package com.agentinfo.service;

import com.agentinfo.entity.Consultation;
import com.agentinfo.repository.ConsultationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConsultationService {
    
    private final ConsultationRepository consultationRepository;
    private static final Long ADMIN_ID = 1L; // 假设管理员ID为1
    
    public ConsultationService(ConsultationRepository consultationRepository) {
        this.consultationRepository = consultationRepository;
    }
    
    /**
     * 获取用户相关的所有咨询消息
     * @param userId 用户ID
     * @param role 用户角色
     * @return 咨询消息列表
     */
    public List<Consultation> getUserConsultations(Long userId, String role) {
        if ("ADMIN".equals(role)) {
            // 管理员可以看到所有咨询消息
            return consultationRepository.findAdminConsultations(userId);
        } else {
            // 普通用户只能看到与管理员的通信记录
            return consultationRepository.findUserConsultations(userId, ADMIN_ID);
        }
    }
    
    /**
     * 发送新的咨询消息
     * @param userId 发送者用户ID
     * @param role 发送者角色
     * @param content 消息内容
     * @param receiverId 接收者ID（可选）
     * @return 发送成功的消息对象
     */
    public Consultation sendConsultation(Long userId, String role, String content, Long receiverId) {
        System.out.println("Service - sendConsultation called with userId: " + userId + ", role: " + role + ", content: " + content + ", receiverId: " + receiverId);
        
        if (userId == null) {
            System.out.println("Service - userId is null");
            throw new IllegalArgumentException("用户ID不能为空");
        }
        
        if (content == null || content.trim().isEmpty()) {
            System.out.println("Service - content is null or empty");
            throw new IllegalArgumentException("消息内容不能为空");
        }
        
        if (content.length() > 1000) {
            System.out.println("Service - content is too long");
            throw new IllegalArgumentException("消息内容过长，最多1000个字符");
        }
        
        Consultation consultation = new Consultation();
        consultation.setSenderId(userId);
        consultation.setContent(content.trim()); // 去除首尾空格
        consultation.setIsRead(false);
        
        System.out.println("Service - role: " + role);
        if ("ADMIN".equals(role)) {
            // 管理员发送消息需要指定接收者
            if (receiverId == null) {
                System.out.println("Service - receiverId is null for admin");
                throw new IllegalArgumentException("管理员发送消息必须指定接收者");
            }
            if (receiverId <= 0) {
                System.out.println("Service - receiverId is invalid: " + receiverId);
                throw new IllegalArgumentException("接收者ID必须是正整数");
            }
            consultation.setReceiverId(receiverId);
        } else {
            // 普通用户发送消息默认发送给管理员
            System.out.println("Service - setting receiverId to ADMIN_ID: " + ADMIN_ID);
            consultation.setReceiverId(ADMIN_ID);
        }
        
        try {
            System.out.println("Service - saving consultation: " + consultation);
            Consultation saved = consultationRepository.save(consultation);
            System.out.println("Service - consultation saved: " + saved);
            return saved;
        } catch (Exception e) {
            System.out.println("Service - exception during save: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("保存消息失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 标记消息为已读
     * @param messageIds 消息ID列表
     * @param userId 用户ID
     */
    @Transactional
    public void markAsRead(List<Long> messageIds, Long userId) {
        consultationRepository.markAsRead(messageIds, userId);
    }
    
    /**
     * 获取用户未读消息数量
     * @param userId 用户ID
     * @return 未读消息数量
     */
    public long getUnreadCount(Long userId) {
        return consultationRepository.countUnreadByUserId(userId);
    }
}
