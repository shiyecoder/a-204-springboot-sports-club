package com.yecao.club.controller;

import com.yecao.club.common.Result;
import com.yecao.club.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 仪表盘控制器 - 提供首页数据统计接口
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private VenueService venueService;

    @Autowired
    private EquipmentService equipmentService;

    @Autowired
    private ActivityRegistrationService activityRegistrationService;

    @Autowired
    private VenueReservationService venueReservationService;

    @Autowired
    private EquipmentBorrowService equipmentBorrowService;

    /** 获取仪表盘统计数据 */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> data = new HashMap<>();
        data.put("userTotal", sysUserService.countTotal());
        data.put("activityTotal", activityService.countTotal());
        data.put("venueTotal", venueService.countTotal());
        data.put("equipmentTotal", equipmentService.countTotal());
        data.put("registrationTotal", activityRegistrationService.countTotal());
        data.put("venueReservationTotal", venueReservationService.countTotal());
        data.put("equipmentBorrowTotal", equipmentBorrowService.countTotal());
        return Result.success(data);
    }

    /** 获取近7天活动报名趋势 */
    @GetMapping("/registrationTrend")
    public Result<List<Map<String, Object>>> registrationTrend() {
        return Result.success(activityService.countRegistrationByDay());
    }

    /** 获取场地类型分布统计 */
    @GetMapping("/venueTypeStats")
    public Result<List<Map<String, Object>>> venueTypeStats() {
        return Result.success(venueService.countByType());
    }

    /** 获取会员等级分布统计 */
    @GetMapping("/memberLevelStats")
    public Result<List<Map<String, Object>>> memberLevelStats() {
        return Result.success(sysUserService.countByMemberLevel());
    }

    /** 获取活动类型分布统计 */
    @GetMapping("/activityTypeStats")
    public Result<List<Map<String, Object>>> activityTypeStats() {
        return Result.success(activityService.countByType());
    }
}
