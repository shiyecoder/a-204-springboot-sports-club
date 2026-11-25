package com.yecao.club.controller;

import com.yecao.club.common.PageResult;
import com.yecao.club.common.Result;
import com.yecao.club.entity.SysUser;
import com.yecao.club.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 员工管理控制器
 */
@RestController
@RequestMapping("/api/employee")
public class EmployeeController {

    @Autowired
    private SysUserService sysUserService;

    /** 分页查询员工列表（角色ID为2的用户） */
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone) {
        return Result.success(sysUserService.findByRoleId(pageNum, pageSize, 2L, username, phone));
    }

    /** 新增员工 */
    @PostMapping
    public Result<Void> add(@RequestBody SysUser user) {
        user.setRoleId(2L);
        try {
            sysUserService.insert(user);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 更新员工信息 */
    @PutMapping
    public Result<Void> update(@RequestBody SysUser user) {
        sysUserService.update(user);
        return Result.success();
    }

    /** 删除员工 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysUserService.deleteById(id);
        return Result.success();
    }
}
