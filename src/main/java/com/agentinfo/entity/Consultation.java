package com.agentinfo.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "consultation")
@Data
public class Consultation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sender_id")
    private Long senderId;  // 发送者用户ID

    @Column(name = "receiver_id")
    private Long receiverId;  // 接收者用户ID

    @Column(name = "content", length = 1000)
    private String content;  // 消息内容

    @Column(name = "create_time")
    private LocalDateTime createTime;  // 创建时间

    @Column(name = "is_read")
    private Boolean isRead = false;  // 是否已读

    @PrePersist
    protected void onCreate() {
        if (createTime == null) {
            createTime = LocalDateTime.now();
        }
    }
    
    // 为前端提供read属性访问
    public Boolean getRead() {
        return isRead;
    }
}
