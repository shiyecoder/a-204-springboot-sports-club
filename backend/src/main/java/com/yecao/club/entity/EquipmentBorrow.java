package com.yecao.club.entity;

import lombok.Data;
import java.util.Date;

/**
 * 器材借用实体类
 */
@Data
public class EquipmentBorrow {
    private Long id;
    private Long equipmentId;
    private Long userId;
    private Integer borrowCount;
    private Date borrowTime;
    private Date returnTime;
    private Date actualReturnTime;
    private Integer status;
    private String remark;
    private Date createTime;
    private Date updateTime;
    /** 器材名称(非数据库字段) */
    private String equipmentName;
    /** 用户名称(非数据库字段) */
    private String userName;
}
