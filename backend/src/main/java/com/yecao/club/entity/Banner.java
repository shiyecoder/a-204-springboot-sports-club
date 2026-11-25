package com.yecao.club.entity;

import lombok.Data;
import java.util.Date;

/**
 * 轮播图实体类
 */
@Data
public class Banner {
    private Long id;
    private String title;
    private String description;
    private String image;
    private String linkUrl;
    private Integer sortOrder;
    private Integer status;
    private Long createBy;
    private Date createTime;
    private Date updateTime;
    private String createByName;
}
