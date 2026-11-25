package com.yecao.club.controller;

import com.yecao.club.common.PageResult;
import com.yecao.club.common.Result;
import com.yecao.club.entity.Activity;
import com.yecao.club.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 活动管理控制器
 */
@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    /** 分页查询活动列表 */
    @GetMapping("/list")
    public Result<PageResult<Activity>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status) {
        return Result.success(activityService.findList(pageNum, pageSize, name, type, status));
    }

    /** 根据ID查询活动 */
    @GetMapping("/{id}")
    public Result<Activity> getById(@PathVariable Long id) {
        return Result.success(activityService.findById(id));
    }

    /** 新增活动 */
    @PostMapping
    public Result<Void> add(@RequestBody Activity activity) {
        activityService.insert(activity);
        return Result.success();
    }

    /** 更新活动 */
    @PutMapping
    public Result<Void> update(@RequestBody Activity activity) {
        activityService.update(activity);
        return Result.success();
    }

    /** 删除活动 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        activityService.deleteById(id);
        return Result.success();
    }
}
