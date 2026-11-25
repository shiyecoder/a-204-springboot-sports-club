package com.yecao.club.controller;

import com.yecao.club.common.PageResult;
import com.yecao.club.common.Result;
import com.yecao.club.entity.Venue;
import com.yecao.club.service.VenueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 场地管理控制器
 */
@RestController
@RequestMapping("/api/venue")
public class VenueController {

    @Autowired
    private VenueService venueService;

    /** 分页查询场地列表 */
    @GetMapping("/list")
    public Result<PageResult<Venue>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status) {
        return Result.success(venueService.findList(pageNum, pageSize, name, type, status));
    }

    /** 根据ID查询场地 */
    @GetMapping("/{id}")
    public Result<Venue> getById(@PathVariable Long id) {
        return Result.success(venueService.findById(id));
    }

    /** 新增场地 */
    @PostMapping
    public Result<Void> add(@RequestBody Venue venue) {
        venueService.insert(venue);
        return Result.success();
    }

    /** 更新场地 */
    @PutMapping
    public Result<Void> update(@RequestBody Venue venue) {
        venueService.update(venue);
        return Result.success();
    }

    /** 删除场地 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        venueService.deleteById(id);
        return Result.success();
    }
}
