package com.yecao.club.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yecao.club.common.PageResult;
import com.yecao.club.entity.Feedback;
import com.yecao.club.mapper.FeedbackMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 反馈业务逻辑层
 */
@Service
public class FeedbackService {

    @Autowired
    private FeedbackMapper feedbackMapper;

    /**
     * 分页查询反馈列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param userId 用户ID
     * @param status 状态
     * @return 分页结果
     */
    public PageResult<Feedback> findList(Integer pageNum, Integer pageSize, Long userId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Feedback> list = feedbackMapper.findList(userId, status);
        return new PageResult<>(new PageInfo<>(list).getTotal(), list);
    }

    /**
     * 根据ID查询反馈
     * @param id 反馈ID
     * @return 反馈信息
     */
    public Feedback findById(Long id) {
        return feedbackMapper.findById(id);
    }

    /**
     * 新增反馈
     * @param feedback 反馈信息
     */
    public void insert(Feedback feedback) {
        feedback.setCreateTime(new Date());
        feedback.setStatus(0);
        feedbackMapper.insert(feedback);
    }

    /**
     * 更新反馈信息
     * @param feedback 反馈信息
     */
    public void update(Feedback feedback) {
        feedbackMapper.update(feedback);
    }

    /**
     * 根据ID删除反馈
     * @param id 反馈ID
     */
    public void deleteById(Long id) {
        feedbackMapper.deleteById(id);
    }

    /**
     * 回复反馈
     * @param id 反馈ID
     * @param reply 回复内容
     * @param replyBy 回复人ID
     */
    public void reply(Long id, String reply, Long replyBy) {
        Feedback feedback = new Feedback();
        feedback.setId(id);
        feedback.setReply(reply);
        feedback.setReplyBy(replyBy);
        feedback.setReplyTime(new Date());
        feedback.setStatus(1);
        feedbackMapper.update(feedback);
    }
}
