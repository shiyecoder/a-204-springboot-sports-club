package com.yecao.club.entity;

import lombok.Data;
import java.util.Date;

/**
 * 公告实体类
 */
@Data
public class Notice {
    private Long id;
    private String title;
    private String content;
    private String type;
    private Integer status;
    private Long createBy;
    private Date createTime;
    private Date updateTime;
    /** 发布人名称(非数据库字段) */
    private String createByName;
}
