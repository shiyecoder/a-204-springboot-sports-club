package com.yecao.club.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户实体类
 */
@Data
public class SysUser {
    /** 用户ID */
    private Long id;
    /** 用户名 */
    private String username;
    /** 密码 */
    private String password;
    /** 昵称 */
    private String nickname;
    /** 头像路径 */
    private String avatar;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    /** 性别: 0-男 1-女 */
    private Integer gender;
    /** 状态: 0-禁用 1-启用 */
    private Integer status;
    /** 角色ID */
    private Long roleId;
    /** 会员等级: 0-普通 1-银牌 2-金牌 3-钻石 */
    private Integer memberLevel;
    /** 积分 */
    private Integer points;
    /** 账户余额 */
    private BigDecimal balance;
    /** 支付密码(MD5) */
    private String payPassword;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
    /** 角色名称(非数据库字段) */
    private String roleName;
}
