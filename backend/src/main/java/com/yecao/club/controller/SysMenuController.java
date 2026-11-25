package com.yecao.club.controller;

import com.yecao.club.common.Result;
import com.yecao.club.entity.SysMenu;
import com.yecao.club.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 菜单管理控制器
 */
@RestController
@RequestMapping("/api/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    /** 查询所有菜单（树形结构） */
    @GetMapping("/list")
    public Result<List<SysMenu>> list() {
        return Result.success(sysMenuService.findAll());
    }

    /** 根据角色ID查询菜单（用于动态菜单加载） */
    @GetMapping("/role/{roleId}")
    public Result<List<SysMenu>> findByRoleId(@PathVariable Long roleId) {
        return Result.success(sysMenuService.findByRoleId(roleId));
    }

    /** 根据ID查询菜单 */
    @GetMapping("/{id}")
    public Result<SysMenu> getById(@PathVariable Long id) {
        return Result.success(sysMenuService.findById(id));
    }

    /** 新增菜单 */
    @PostMapping
    public Result<Void> add(@RequestBody SysMenu menu) {
        sysMenuService.insert(menu);
        return Result.success();
    }

    /** 更新菜单 */
    @PutMapping
    public Result<Void> update(@RequestBody SysMenu menu) {
        sysMenuService.update(menu);
        return Result.success();
    }

    /** 删除菜单 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysMenuService.deleteById(id);
        return Result.success();
    }
}
