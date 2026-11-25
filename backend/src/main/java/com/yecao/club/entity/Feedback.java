package com.yecao.club.entity;

import lombok.Data;
import java.util.Date;

/**
 * 反馈实体类
 */
@Data
public class Feedback {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String reply;
    private Long replyBy;
    private Date replyTime;
    private Integer status;
    private Date createTime;
    /** 用户名称(非数据库字段) */
    private String userName;
    /** 回复人名称(非数据库字段) */
    private String replyByName;
}
