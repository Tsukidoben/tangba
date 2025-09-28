package com.agentinfo.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "agent_applications")
@Data
public class AgentApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id")
    private Long productId;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "applicant_name")
    private String applicantName;

    private String contact;
    private String region;

    @Column(name = "agent_type")
    private String agentType;

    private String remarks;
    
    private String gender;
    
    @Column(name = "id_card")
    private String idCard;

    @Column(name = "apply_time")
    private LocalDateTime applyTime;

    @Column(name = "status")
    private String status = "PENDING"; // 默认状态为待处理 (PENDING, APPROVED, REJECTED)

    private String reply;

    @Column(name = "updated_time")
    private LocalDateTime updatedTime;
    
    @Column(name = "create_time")
    private LocalDateTime createTime;

    // Constructors
    public AgentApplication() {}

    public AgentApplication(Long productId, String productName, String applicantName,
                           String contact, String region, String agentType, String remarks) {
        this.productId = productId;
        this.productName = productName;
        this.applicantName = applicantName;
        this.contact = contact;
        this.region = region;
        this.agentType = agentType;
        this.remarks = remarks;
        this.applyTime = LocalDateTime.now();
        this.updatedTime = LocalDateTime.now();
        this.createTime = LocalDateTime.now();
        this.status = "PENDING"; // 默认状态
    }

    @PrePersist
    public void prePersist() {
        if (createTime == null) {
            createTime = LocalDateTime.now();
        }
        if (applyTime == null) {
            applyTime = LocalDateTime.now();
        }
        if (updatedTime == null) {
            updatedTime = LocalDateTime.now();
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedTime = LocalDateTime.now();
    }

    // 为前端提供格式化的时间字段
    public String getCreatedTime() {
        return applyTime != null ? applyTime.toString() : "";
    }

    public String getUpdatedTime() {
        return updatedTime != null ? updatedTime.toString() : "";
    }
}
