package com.yecao.club.controller;

import com.yecao.club.common.PageResult;
import com.yecao.club.common.Result;
import com.yecao.club.entity.Banner;
import com.yecao.club.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 轮播图管理控制器
 */
@RestController
@RequestMapping("/api/banner")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    /** 分页查询轮播图列表（管理端） */
    @GetMapping("/list")
    public Result<PageResult<Banner>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Integer status) {
        return Result.success(bannerService.findList(pageNum, pageSize, title, status));
    }

    /** 查询已启用的轮播图（用户端首页） */
    @GetMapping("/enabled")
    public Result<List<Banner>> enabled() {
        return Result.success(bannerService.findEnabled());
    }

    @GetMapping("/{id}")
    public Result<Banner> getById(@PathVariable Long id) {
        return Result.success(bannerService.findById(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody Banner banner) {
        bannerService.insert(banner);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Banner banner) {
        bannerService.update(banner);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bannerService.deleteById(id);
        return Result.success();
    }
}
