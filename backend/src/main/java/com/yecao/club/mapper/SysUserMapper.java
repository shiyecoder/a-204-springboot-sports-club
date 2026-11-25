package com.yecao.club.mapper;

import com.yecao.club.entity.SysUser;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 用户数据访问接口
 */
public interface SysUserMapper {
    /** 根据用户名查询用户 */
    SysUser findByUsername(@Param("username") String username);
    /** 根据ID查询用户 */
    SysUser findById(@Param("id") Long id);
    /** 分页查询用户列表 */
    List<SysUser> findList(@Param("username") String username, @Param("phone") String phone, @Param("status") Integer status);
    /** 新增用户 */
    int insert(SysUser user);
    /** 更新用户 */
    int update(SysUser user);
    /** 删除用户 */
    int deleteById(@Param("id") Long id);
    /** 更新密码 */
    int updatePassword(@Param("id") Long id, @Param("password") String password);
    /** 更新头像 */
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);
    /** 统计用户总数 */
    int countTotal();
    /** 按会员等级统计 */
    List<Map<String, Object>> countByMemberLevel();
    /** 查询会员列表 */
    List<SysUser> findMemberList(@Param("username") String username, @Param("memberLevel") Integer memberLevel);
    /** 按角色查询用户列表 */
    List<SysUser> findByRoleId(@Param("roleId") Long roleId);
    /** 按角色查询用户列表（带搜索条件） */
    List<SysUser> findByRoleIdWithSearch(@Param("roleId") Long roleId, @Param("username") String username, @Param("phone") String phone);
    /** 扣减余额 */
    int deductBalance(@Param("id") Long id, @Param("amount") BigDecimal amount);
    /** 增加余额 */
    int addBalance(@Param("id") Long id, @Param("amount") BigDecimal amount);
    /** 更新支付密码 */
    int updatePayPassword(@Param("id") Long id, @Param("payPassword") String payPassword);
}
