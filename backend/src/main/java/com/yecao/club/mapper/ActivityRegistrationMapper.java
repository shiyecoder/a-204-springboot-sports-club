package com.yecao.club.mapper;

import com.yecao.club.entity.ActivityRegistration;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 活动报名数据访问接口
 */
public interface ActivityRegistrationMapper {
    List<ActivityRegistration> findList(@Param("activityId") Long activityId, @Param("userId") Long userId, @Param("status") Integer status);
    ActivityRegistration findById(@Param("id") Long id);
    int insert(ActivityRegistration registration);
    int update(ActivityRegistration registration);
    int deleteById(@Param("id") Long id);
    /** 查询用户某活动的报名记录 */
    ActivityRegistration findByActivityAndUser(@Param("activityId") Long activityId, @Param("userId") Long userId);
    int countTotal();
}
