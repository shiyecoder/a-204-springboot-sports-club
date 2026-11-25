package com.yecao.club.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yecao.club.common.PageResult;
import com.yecao.club.entity.Activity;
import com.yecao.club.entity.ActivityRegistration;
import com.yecao.club.mapper.ActivityMapper;
import com.yecao.club.mapper.ActivityRegistrationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class ActivityRegistrationService {

    @Autowired
    private ActivityRegistrationMapper activityRegistrationMapper;
    @Autowired
    private ActivityMapper activityMapper;
    @Autowired
    private SysUserService sysUserService;

    public PageResult<ActivityRegistration> findList(Integer pageNum, Integer pageSize, Long activityId, Long userId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<ActivityRegistration> list = activityRegistrationMapper.findList(activityId, userId, status);
        return new PageResult<>(new PageInfo<>(list).getTotal(), list);
    }

    public ActivityRegistration findById(Long id) {
        return activityRegistrationMapper.findById(id);
    }

    /**
     * 用户报名活动（含支付）
     */
    @Transactional
    public void signUp(Long activityId, Long userId, String payPassword) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        if (activity.getStatus() != 1) {
            throw new RuntimeException("该活动当前不在报名阶段");
        }
        if (activity.getCurrentMembers() >= activity.getMaxMembers()) {
            throw new RuntimeException("报名人数已满");
        }
        ActivityRegistration existing = activityRegistrationMapper.findByActivityAndUser(activityId, userId);
        if (existing != null && (existing.getStatus() == 0 || existing.getStatus() == 1)) {
            throw new RuntimeException("您已报名该活动，请勿重复报名");
        }
        BigDecimal fee = activity.getFee() != null ? activity.getFee() : BigDecimal.ZERO;
        if (fee.compareTo(BigDecimal.ZERO) > 0) {
            if (!sysUserService.verifyPayPassword(userId, payPassword)) {
                throw new RuntimeException("支付密码错误");
            }
            sysUserService.deductBalance(userId, fee);
        }
        ActivityRegistration reg = new ActivityRegistration();
        reg.setActivityId(activityId);
        reg.setUserId(userId);
        reg.setStatus(0);
        reg.setAmount(fee);
        reg.setCreateTime(new Date());
        reg.setUpdateTime(new Date());
        activityRegistrationMapper.insert(reg);
    }

    public void insert(ActivityRegistration registration) {
        registration.setCreateTime(new Date());
        registration.setUpdateTime(new Date());
        activityRegistrationMapper.insert(registration);
    }

    /**
     * 更新报名状态（含退款逻辑）
     */
    @Transactional
    public void update(ActivityRegistration registration) {
        if (registration.getStatus() != null && (registration.getStatus() == 2 || registration.getStatus() == 3)) {
            ActivityRegistration old = activityRegistrationMapper.findById(registration.getId());
            if (old != null && old.getAmount() != null && old.getAmount().compareTo(BigDecimal.ZERO) > 0) {
                if (old.getStatus() == 0 || old.getStatus() == 1) {
                    sysUserService.refundBalance(old.getUserId(), old.getAmount());
                }
            }
        }
        registration.setUpdateTime(new Date());
        activityRegistrationMapper.update(registration);
    }

    @Transactional
    public void deleteById(Long id) {
        ActivityRegistration old = activityRegistrationMapper.findById(id);
        if (old != null && old.getAmount() != null && old.getAmount().compareTo(BigDecimal.ZERO) > 0) {
            if (old.getStatus() == 0 || old.getStatus() == 1) {
                sysUserService.refundBalance(old.getUserId(), old.getAmount());
            }
        }
        activityRegistrationMapper.deleteById(id);
    }

    public int countTotal() {
        return activityRegistrationMapper.countTotal();
    }
}
