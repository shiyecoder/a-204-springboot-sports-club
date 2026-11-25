package com.yecao.club.controller;

import com.yecao.club.common.PageResult;
import com.yecao.club.common.Result;
import com.yecao.club.entity.VenueReservation;
import com.yecao.club.service.VenueReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.text.SimpleDateFormat;
import java.util.Map;

/**
 * 场地预约管理控制器
 */
@RestController
@RequestMapping("/api/venueReservation")
public class VenueReservationController {

    @Autowired
    private VenueReservationService venueReservationService;

    /** 分页查询场地预约列表 */
    @GetMapping("/list")
    public Result<PageResult<VenueReservation>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long venueId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        return Result.success(venueReservationService.findList(pageNum, pageSize, venueId, userId, status));
    }

    /** 根据ID查询场地预约 */
    @GetMapping("/{id}")
    public Result<VenueReservation> getById(@PathVariable Long id) {
        return Result.success(venueReservationService.findById(id));
    }

    /** 用户预约场地（含支付和冲突检测） */
    @PostMapping("/reserve")
    public Result<Void> reserve(@RequestBody Map<String, String> params) {
        try {
            Long venueId = Long.parseLong(params.get("venueId"));
            Long userId = Long.parseLong(params.get("userId"));
            String remark = params.get("remark");
            String payPassword = params.get("payPassword");
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            java.util.Date startTime = sdf.parse(params.get("startTime"));
            java.util.Date endTime = sdf.parse(params.get("endTime"));
            venueReservationService.reserve(venueId, userId, startTime, endTime, remark, payPassword);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("参数格式错误");
        }
    }

    /** 新增场地预约（管理端） */
    @PostMapping
    public Result<Void> add(@RequestBody VenueReservation reservation) {
        venueReservationService.insert(reservation);
        return Result.success();
    }

    /** 更新场地预约（含退款逻辑） */
    @PutMapping
    public Result<Void> update(@RequestBody VenueReservation reservation) {
        try {
            venueReservationService.update(reservation);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /** 删除场地预约 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            venueReservationService.deleteById(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
