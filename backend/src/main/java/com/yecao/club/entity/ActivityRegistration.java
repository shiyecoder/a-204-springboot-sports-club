package com.yecao.club.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 活动报名实体类
 */
@Data
public class ActivityRegistration {
    private Long id;
    private Long activityId;
    private Long userId;
    private Integer status;
    private BigDecimal amount;
    private String evaluation;
    private Integer rating;
    private Date createTime;
    private Date updateTime;
    /** 活动名称(非数据库字段) */
    private String activityName;
    /** 用户名称(非数据库字段) */
    private String userName;
}
