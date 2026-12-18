package com.campus.lostfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("claim_followup")
public class ClaimFollowup {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long claimId;
    private Long auditorId;
    private String question;
    private String reply;
    private LocalDateTime replyTime;
    private LocalDateTime createTime;
}
