package com.yecao.club.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 场地预约实体类
 */
@Data
public class VenueReservation {
    private Long id;
    private Long venueId;
    private Long userId;
    private Date startTime;
    private Date endTime;
    private Integer status;
    private BigDecimal amount;
    private String remark;
    private Date createTime;
    private Date updateTime;
    /** 场地名称(非数据库字段) */
    private String venueName;
    /** 用户名称(非数据库字段) */
    private String userName;
}
