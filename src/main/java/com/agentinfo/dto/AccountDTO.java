package com.agentinfo.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AccountDTO {
    private Long id;
    private String username;
    private String role;
    private LocalDateTime createTime;
    private LocalDateTime lastLoginTime;
}
