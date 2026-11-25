package com.yecao.club.mapper;

import com.yecao.club.entity.Activity;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 活动数据访问接口
 */
public interface ActivityMapper {
    List<Activity> findList(@Param("name") String name, @Param("type") String type, @Param("status") Integer status);
    Activity findById(@Param("id") Long id);
    int insert(Activity activity);
    int update(Activity activity);
    int deleteById(@Param("id") Long id);
    int countTotal();
    /** 按类型统计活动数 */
    List<Map<String, Object>> countByType();
    /** 近7天每天报名人数统计 */
    List<Map<String, Object>> countRegistrationByDay();
}
