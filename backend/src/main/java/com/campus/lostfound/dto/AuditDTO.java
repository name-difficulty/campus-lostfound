package com.campus.lostfound.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AuditDTO {
    @NotNull(message = "审核结果不能为空")
    private String result;
    private String opinion;
}
