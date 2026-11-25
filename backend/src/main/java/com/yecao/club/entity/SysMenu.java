package com.yecao.club.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 菜单实体类
 */
@Data
public class SysMenu {
    /** 菜单ID */
    private Long id;
    /** 菜单名称 */
    private String menuName;
    /** 父菜单ID */
    private Long parentId;
    /** 排序 */
    private Integer orderNum;
    /** 路由地址 */
    private String path;
    /** 组件路径 */
    private String component;
    /** 菜单图标 */
    private String icon;
    /** 是否显示: 0-隐藏 1-显示 */
    private Integer visible;
    /** 状态 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 子菜单列表(非数据库字段) */
    private List<SysMenu> children;
}
