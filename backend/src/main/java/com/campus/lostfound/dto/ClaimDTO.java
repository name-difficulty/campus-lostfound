package com.campus.lostfound.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ClaimDTO {
    @NotNull(message = "启事ID不能为空")
    private Long itemId;
    private String featureDesc;
    private String contactInfo;
}
