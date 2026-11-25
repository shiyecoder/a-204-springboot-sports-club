package com.yecao.club.entity;

import lombok.Data;
import java.util.Date;

/**
 * 器材实体类
 */
@Data
public class Equipment {
    private Long id;
    private String name;
    private String type;
    private Integer totalCount;
    private Integer availableCount;
    private String image;
    private Integer status;
    private String description;
    private Date createTime;
    private Date updateTime;
}
