package com.yecao.club.controller;

import com.yecao.club.common.PageResult;
import com.yecao.club.common.Result;
import com.yecao.club.entity.SysUser;
import com.yecao.club.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 会员管理控制器
 */
@RestController
@RequestMapping("/api/member")
public class MemberController {

    @Autowired
    private SysUserService sysUserService;

    /** 分页查询会员列表 */
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer memberLevel) {
        return Result.success(sysUserService.findMemberList(pageNum, pageSize, username, memberLevel));
    }

    /** 更新会员等级/积分 */
    @PutMapping
    public Result<Void> update(@RequestBody SysUser user) {
        sysUserService.update(user);
        return Result.success();
    }
}
