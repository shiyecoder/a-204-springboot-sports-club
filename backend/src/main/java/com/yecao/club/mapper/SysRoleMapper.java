package com.yecao.club.mapper;

import com.yecao.club.entity.SysRole;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 角色数据访问接口
 */
public interface SysRoleMapper {
    /** 查询所有角色 */
    List<SysRole> findAll();
    /** 根据ID查询角色 */
    SysRole findById(@Param("id") Long id);
    /** 新增角色 */
    int insert(SysRole role);
    /** 更新角色 */
    int update(SysRole role);
    /** 删除角色 */
    int deleteById(@Param("id") Long id);
}
