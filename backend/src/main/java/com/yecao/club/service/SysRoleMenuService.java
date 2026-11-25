package com.yecao.club.service;

import com.yecao.club.mapper.SysRoleMenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色菜单关联业务逻辑层
 */
@Service
public class SysRoleMenuService {

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    /**
     * 根据角色ID查询菜单ID列表
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    public List<Long> findMenuIdsByRoleId(Long roleId) {
        return sysRoleMenuMapper.findMenuIdsByRoleId(roleId);
    }

    /**
     * 为角色分配菜单权限（先删除旧关联，再批量插入新关联）
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     */
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        // 先删除该角色原有的菜单关联
        sysRoleMenuMapper.deleteByRoleId(roleId);
        // 批量插入新的菜单关联
        if (menuIds != null && !menuIds.isEmpty()) {
            sysRoleMenuMapper.batchInsert(roleId, menuIds);
        }
    }
}
