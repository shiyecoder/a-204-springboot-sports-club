package com.yecao.club.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 场地实体类
 */
@Data
public class Venue {
    private Long id;
    private String name;
    private String type;
    private String location;
    private Integer capacity;
    private BigDecimal fee;
    private String image;
    private Integer status;
    private String description;
    private Date createTime;
    private Date updateTime;
}
