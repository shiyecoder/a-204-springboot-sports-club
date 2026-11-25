package com.yecao.club.controller;

import com.yecao.club.common.Result;
import com.yecao.club.entity.SysRole;
import com.yecao.club.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/api/role")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /** 查询所有角色 */
    @GetMapping("/list")
    public Result<List<SysRole>> list() {
        return Result.success(sysRoleService.findAll());
    }

    /** 根据ID查询角色 */
    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable Long id) {
        return Result.success(sysRoleService.findById(id));
    }

    /** 新增角色 */
    @PostMapping
    public Result<Void> add(@RequestBody SysRole role) {
        sysRoleService.insert(role);
        return Result.success();
    }

    /** 更新角色 */
    @PutMapping
    public Result<Void> update(@RequestBody SysRole role) {
        sysRoleService.update(role);
        return Result.success();
    }

    /** 删除角色 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysRoleService.deleteById(id);
        return Result.success();
    }
}
