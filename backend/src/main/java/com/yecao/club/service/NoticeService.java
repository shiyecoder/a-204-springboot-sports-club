package com.yecao.club.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yecao.club.common.PageResult;
import com.yecao.club.entity.Notice;
import com.yecao.club.mapper.NoticeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 公告业务逻辑层
 */
@Service
public class NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    /**
     * 分页查询公告列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param title 公告标题（模糊查询）
     * @param type 公告类型
     * @param status 状态
     * @return 分页结果
     */
    public PageResult<Notice> findList(Integer pageNum, Integer pageSize, String title, String type, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> list = noticeMapper.findList(title, type, status);
        return new PageResult<>(new PageInfo<>(list).getTotal(), list);
    }

    /**
     * 根据ID查询公告
     * @param id 公告ID
     * @return 公告信息
     */
    public Notice findById(Long id) {
        return noticeMapper.findById(id);
    }

    /**
     * 新增公告
     * @param notice 公告信息
     */
    public void insert(Notice notice) {
        notice.setCreateTime(new Date());
        notice.setUpdateTime(new Date());
        noticeMapper.insert(notice);
    }

    /**
     * 更新公告信息
     * @param notice 公告信息
     */
    public void update(Notice notice) {
        notice.setUpdateTime(new Date());
        noticeMapper.update(notice);
    }

    /**
     * 根据ID删除公告
     * @param id 公告ID
     */
    public void deleteById(Long id) {
        noticeMapper.deleteById(id);
    }
}
