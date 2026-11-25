package com.yecao.club.controller;

import com.yecao.club.common.PageResult;
import com.yecao.club.common.Result;
import com.yecao.club.entity.Notice;
import com.yecao.club.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 公告管理控制器
 */
@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    /** 分页查询公告列表 */
    @GetMapping("/list")
    public Result<PageResult<Notice>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status) {
        return Result.success(noticeService.findList(pageNum, pageSize, title, type, status));
    }

    /** 根据ID查询公告 */
    @GetMapping("/{id}")
    public Result<Notice> getById(@PathVariable Long id) {
        return Result.success(noticeService.findById(id));
    }

    /** 新增公告 */
    @PostMapping
    public Result<Void> add(@RequestBody Notice notice) {
        noticeService.insert(notice);
        return Result.success();
    }

    /** 更新公告 */
    @PutMapping
    public Result<Void> update(@RequestBody Notice notice) {
        noticeService.update(notice);
        return Result.success();
    }

    /** 删除公告 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.deleteById(id);
        return Result.success();
    }
}
