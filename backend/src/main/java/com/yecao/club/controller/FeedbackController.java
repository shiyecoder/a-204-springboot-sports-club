package com.yecao.club.controller;

import com.yecao.club.common.PageResult;
import com.yecao.club.common.Result;
import com.yecao.club.entity.Feedback;
import com.yecao.club.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * 反馈管理控制器
 */
@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    /** 分页查询反馈列表 */
    @GetMapping("/list")
    public Result<PageResult<Feedback>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        return Result.success(feedbackService.findList(pageNum, pageSize, userId, status));
    }

    /** 根据ID查询反馈 */
    @GetMapping("/{id}")
    public Result<Feedback> getById(@PathVariable Long id) {
        return Result.success(feedbackService.findById(id));
    }

    /** 新增反馈 */
    @PostMapping
    public Result<Void> add(@RequestBody Feedback feedback) {
        feedbackService.insert(feedback);
        return Result.success();
    }

    /** 更新反馈 */
    @PutMapping
    public Result<Void> update(@RequestBody Feedback feedback) {
        feedbackService.update(feedback);
        return Result.success();
    }

    /** 回复反馈 */
    @PutMapping("/reply")
    public Result<Void> reply(@RequestBody Map<String, Object> params) {
        Long id = Long.parseLong(params.get("id").toString());
        String reply = params.get("reply").toString();
        Long replyBy = Long.parseLong(params.get("replyBy").toString());
        feedbackService.reply(id, reply, replyBy);
        return Result.success();
    }

    /** 删除反馈 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        feedbackService.deleteById(id);
        return Result.success();
    }
}
