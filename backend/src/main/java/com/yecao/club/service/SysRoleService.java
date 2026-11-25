package com.yecao.club.service;

import com.yecao.club.entity.SysRole;
import com.yecao.club.mapper.SysRoleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 角色业务逻辑层
 */
@Service
public class SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    /**
     * 查询所有角色
     * @return 角色列表
     */
    public List<SysRole> findAll() {
        return sysRoleMapper.findAll();
    }

    /**
     * 根据ID查询角色
     * @param id 角色ID
     * @return 角色信息
     */
    public SysRole findById(Long id) {
        return sysRoleMapper.findById(id);
    }

    /**
     * 新增角色
     * @param role 角色信息
     */
    public void insert(SysRole role) {
        role.setCreateTime(new Date());
        sysRoleMapper.insert(role);
    }

    /**
     * 更新角色信息
     * @param role 角色信息
     */
    public void update(SysRole role) {
        sysRoleMapper.update(role);
    }

    /**
     * 根据ID删除角色
     * @param id 角色ID
     */
    public void deleteById(Long id) {
        sysRoleMapper.deleteById(id);
    }
}
