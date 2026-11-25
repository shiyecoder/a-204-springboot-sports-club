package com.yecao.club.mapper;

import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 角色菜单关联数据访问接口
 */
public interface SysRoleMenuMapper {
    /** 根据角色ID查询菜单ID列表 */
    List<Long> findMenuIdsByRoleId(@Param("roleId") Long roleId);
    /** 根据角色ID删除关联 */
    int deleteByRoleId(@Param("roleId") Long roleId);
    /** 批量插入角色菜单关联 */
    int batchInsert(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);
}
