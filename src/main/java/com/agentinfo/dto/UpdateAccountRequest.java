package com.agentinfo.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class UpdateAccountRequest {
    @NotBlank
    private String role;
}
