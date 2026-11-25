package com.yecao.club.controller;

import com.yecao.club.common.PageResult;
import com.yecao.club.common.Result;
import com.yecao.club.entity.SysUser;
import com.yecao.club.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    /** 用户登录 */
    @PostMapping("/login")
    public Result<SysUser> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        SysUser user = sysUserService.login(username, password);
        if (user != null) {
            return Result.success(user);
        }
        return Result.error("用户名或密码错误");
    }

    /** 用户注册 */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody SysUser user) {
        boolean success = sysUserService.register(user);
        if (success) {
            return Result.success();
        }
        return Result.error("用户名已存在");
    }

    /** 获取用户信息 */
    @GetMapping("/info/{id}")
    public Result<SysUser> getInfo(@PathVariable Long id) {
        return Result.success(sysUserService.findById(id));
    }

    /** 分页查询用户列表 */
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status) {
        return Result.success(sysUserService.findList(pageNum, pageSize, username, phone, status));
    }

    /** 新增用户 */
    @PostMapping
    public Result<Void> add(@RequestBody SysUser user) {
        try {
            sysUserService.insert(user);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 更新用户 */
    @PutMapping
    public Result<Void> update(@RequestBody SysUser user) {
        sysUserService.update(user);
        return Result.success();
    }

    /** 删除用户 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysUserService.deleteById(id);
        return Result.success();
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody Map<String, String> params) {
        Long id = Long.parseLong(params.get("id"));
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        boolean success = sysUserService.updatePassword(id, oldPassword, newPassword);
        if (success) {
            return Result.success();
        }
        return Result.error("原密码不正确");
    }

    /** 重置密码 */
    @PutMapping("/resetPassword/{id}")
    public Result<Void> resetPassword(@PathVariable Long id) {
        sysUserService.resetPassword(id);
        return Result.success();
    }

    /** 更新头像 */
    @PutMapping("/avatar")
    public Result<Void> updateAvatar(@RequestBody Map<String, String> params) {
        Long id = Long.parseLong(params.get("id"));
        String avatar = params.get("avatar");
        sysUserService.updateAvatar(id, avatar);
        return Result.success();
    }

    /** 设置/修改支付密码 */
    @PutMapping("/payPassword")
    public Result<Void> setPayPassword(@RequestBody Map<String, String> params) {
        try {
            Long id = Long.parseLong(params.get("id"));
            String loginPassword = params.get("loginPassword");
            String payPassword = params.get("payPassword");
            sysUserService.setPayPassword(id, loginPassword, payPassword);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 充值余额 */
    @PostMapping("/recharge")
    public Result<Void> recharge(@RequestBody Map<String, String> params) {
        try {
            Long id = Long.parseLong(params.get("id"));
            BigDecimal amount = new BigDecimal(params.get("amount"));
            String payPassword = params.get("payPassword");
            sysUserService.recharge(id, amount, payPassword);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 获取余额 */
    @GetMapping("/balance/{id}")
    public Result<BigDecimal> getBalance(@PathVariable Long id) {
        SysUser user = sysUserService.findById(id);
        if (user != null) {
            return Result.success(user.getBalance());
        }
        return Result.error("用户不存在");
    }
}
