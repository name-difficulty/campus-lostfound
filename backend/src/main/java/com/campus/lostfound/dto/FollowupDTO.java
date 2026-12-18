package com.campus.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FollowupDTO {
    @NotBlank(message = "追问内容不能为空")
    @Size(max = 500, message = "追问内容不能超过500字")
    private String content;
}
