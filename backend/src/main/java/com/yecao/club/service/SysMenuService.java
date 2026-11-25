package com.yecao.club.service;

import com.yecao.club.entity.SysMenu;
import com.yecao.club.mapper.SysMenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 菜单业务逻辑层
 */
@Service
public class SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    /**
     * 查询所有菜单（树形结构）
     * @return 菜单树列表
     */
    public List<SysMenu> findAll() {
        List<SysMenu> allMenus = sysMenuMapper.findAll();
        return buildMenuTree(allMenus);
    }

    /**
     * 根据角色ID查询菜单（树形结构）
     * @param roleId 角色ID
     * @return 菜单树列表
     */
    public List<SysMenu> findByRoleId(Long roleId) {
        List<SysMenu> menus = sysMenuMapper.findByRoleId(roleId);
        return buildMenuTree(menus);
    }

    /**
     * 根据ID查询菜单
     * @param id 菜单ID
     * @return 菜单信息
     */
    public SysMenu findById(Long id) {
        return sysMenuMapper.findById(id);
    }

    /**
     * 新增菜单
     * @param menu 菜单信息
     */
    public void insert(SysMenu menu) {
        menu.setCreateTime(new Date());
        sysMenuMapper.insert(menu);
    }

    /**
     * 更新菜单信息
     * @param menu 菜单信息
     */
    public void update(SysMenu menu) {
        sysMenuMapper.update(menu);
    }

    /**
     * 根据ID删除菜单
     * @param id 菜单ID
     */
    public void deleteById(Long id) {
        sysMenuMapper.deleteById(id);
    }

    /**
     * 将平铺的菜单列表构建为树形结构
     * @param menus 菜单列表
     * @return 树形菜单列表
     */
    public List<SysMenu> buildMenuTree(List<SysMenu> menus) {
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu menu : menus) {
            // 找到顶级菜单（parentId为0或null）
            if (menu.getParentId() == null || menu.getParentId() == 0) {
                // 递归设置子菜单
                menu.setChildren(getChildren(menu.getId(), menus));
                tree.add(menu);
            }
        }
        return tree;
    }

    /**
     * 递归获取子菜单列表
     * @param parentId 父菜单ID
     * @param allMenus 所有菜单列表
     * @return 子菜单列表
     */
    private List<SysMenu> getChildren(Long parentId, List<SysMenu> allMenus) {
        List<SysMenu> children = new ArrayList<>();
        for (SysMenu menu : allMenus) {
            if (menu.getParentId() != null && menu.getParentId().equals(parentId)) {
                // 递归查找子菜单的子菜单
                menu.setChildren(getChildren(menu.getId(), allMenus));
                children.add(menu);
            }
        }
        return children;
    }
}
