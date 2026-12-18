package com.campus.lostfound.dto;

import lombok.Data;

@Data
public class ItemQueryDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String title;
    private String type;
    private Long categoryId;
    private String status;
}
