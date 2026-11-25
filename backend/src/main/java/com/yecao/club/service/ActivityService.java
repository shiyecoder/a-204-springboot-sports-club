package com.yecao.club.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yecao.club.common.PageResult;
import com.yecao.club.entity.Activity;
import com.yecao.club.mapper.ActivityMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 活动业务逻辑层
 */
@Service
public class ActivityService {

    @Autowired
    private ActivityMapper activityMapper;

    /**
     * 分页查询活动列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param name 活动名称（模糊查询）
     * @param type 活动类型
     * @param status 状态
     * @return 分页结果
     */
    public PageResult<Activity> findList(Integer pageNum, Integer pageSize, String name, String type, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Activity> list = activityMapper.findList(name, type, status);
        return new PageResult<>(new PageInfo<>(list).getTotal(), list);
    }

    /**
     * 根据ID查询活动
     * @param id 活动ID
     * @return 活动信息
     */
    public Activity findById(Long id) {
        return activityMapper.findById(id);
    }

    /**
     * 新增活动
     * @param activity 活动信息
     */
    public void insert(Activity activity) {
        activity.setCreateTime(new Date());
        activity.setUpdateTime(new Date());
        activityMapper.insert(activity);
    }

    /**
     * 更新活动信息
     * @param activity 活动信息
     */
    public void update(Activity activity) {
        activity.setUpdateTime(new Date());
        activityMapper.update(activity);
    }

    /**
     * 根据ID删除活动
     * @param id 活动ID
     */
    public void deleteById(Long id) {
        activityMapper.deleteById(id);
    }

    /**
     * 统计活动总数
     * @return 活动总数
     */
    public int countTotal() {
        return activityMapper.countTotal();
    }

    /**
     * 按类型统计活动数
     * @return 统计结果列表
     */
    public List<Map<String, Object>> countByType() {
        return activityMapper.countByType();
    }

    /**
     * 统计近7天每天的报名人数
     * @return 统计结果列表
     */
    public List<Map<String, Object>> countRegistrationByDay() {
        return activityMapper.countRegistrationByDay();
    }
}
