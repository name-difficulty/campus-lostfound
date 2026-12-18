package com.campus.lostfound.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ItemDTO {
    @NotBlank(message = "标题不能为空")
    private String title;
    @NotBlank(message = "类型不能为空")
    private String type;
    private Long categoryId;
    private String location;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime happenTime;
    private String description;
    private String imageUrl;
}
