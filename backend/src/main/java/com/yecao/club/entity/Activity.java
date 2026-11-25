package com.yecao.club.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 活动实体类
 */
@Data
public class Activity {
    private Long id;
    private String name;
    private String type;
    private Date startTime;
    private Date endTime;
    private String location;
    private Integer maxMembers;
    private Integer currentMembers;
    private BigDecimal fee;
    private String image;
    private String description;
    private Integer status;
    private Long createBy;
    private Date createTime;
    private Date updateTime;
    /** 创建人名称(非数据库字段) */
    private String createByName;
}
