package com.yecao.club.controller;

import com.yecao.club.common.PageResult;
import com.yecao.club.common.Result;
import com.yecao.club.entity.ActivityRegistration;
import com.yecao.club.service.ActivityRegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * 活动报名管理控制器
 */
@RestController
@RequestMapping("/api/activityRegistration")
public class ActivityRegistrationController {

    @Autowired
    private ActivityRegistrationService activityRegistrationService;

    /** 分页查询活动报名列表 */
    @GetMapping("/list")
    public Result<PageResult<ActivityRegistration>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        return Result.success(activityRegistrationService.findList(pageNum, pageSize, activityId, userId, status));
    }

    /** 根据ID查询活动报名 */
    @GetMapping("/{id}")
    public Result<ActivityRegistration> getById(@PathVariable Long id) {
        return Result.success(activityRegistrationService.findById(id));
    }

    /** 用户报名（含支付） */
    @PostMapping("/signUp")
    public Result<Void> signUp(@RequestBody Map<String, String> params) {
        try {
            Long activityId = Long.parseLong(params.get("activityId"));
            Long userId = Long.parseLong(params.get("userId"));
            String payPassword = params.get("payPassword");
            activityRegistrationService.signUp(activityId, userId, payPassword);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 新增活动报名（管理端） */
    @PostMapping
    public Result<Void> add(@RequestBody ActivityRegistration registration) {
        activityRegistrationService.insert(registration);
        return Result.success();
    }

    /** 更新活动报名（含退款逻辑） */
    @PutMapping
    public Result<Void> update(@RequestBody ActivityRegistration registration) {
        try {
            activityRegistrationService.update(registration);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 删除活动报名 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            activityRegistrationService.deleteById(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
