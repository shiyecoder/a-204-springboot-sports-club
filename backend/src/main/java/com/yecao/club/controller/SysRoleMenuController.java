package com.yecao.club.controller;

import com.yecao.club.common.Result;
import com.yecao.club.service.SysRoleMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * 角色菜单关联控制器
 */
@RestController
@RequestMapping("/api/roleMenu")
public class SysRoleMenuController {

    @Autowired
    private SysRoleMenuService sysRoleMenuService;

    /** 根据角色ID查询关联的菜单ID列表 */
    @GetMapping("/{roleId}")
    public Result<List<Long>> findMenuIdsByRoleId(@PathVariable Long roleId) {
        return Result.success(sysRoleMenuService.findMenuIdsByRoleId(roleId));
    }

    /** 为角色分配菜单权限 */
    @PostMapping("/assign")
    @SuppressWarnings("unchecked")
    public Result<Void> assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.parseLong(params.get("roleId").toString());
        List<Integer> rawIds = (List<Integer>) params.get("menuIds");
        List<Long> menuIds = rawIds.stream().map(id -> Long.valueOf(id.toString())).collect(java.util.stream.Collectors.toList());
        sysRoleMenuService.assignMenus(roleId, menuIds);
        return Result.success();
    }
}
