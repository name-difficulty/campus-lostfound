package com.campus.lostfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("lost_found_item")
public class Item {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String type;
    private Long categoryId;
    private String location;
    private LocalDateTime happenTime;
    private String description;
    private String imageUrl;
    private Long userId;
    private String status;
    private LocalDateTime createTime;
}
