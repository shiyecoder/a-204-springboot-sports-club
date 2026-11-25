package com.yecao.club.mapper;

import com.yecao.club.entity.Feedback;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 反馈数据访问接口
 */
public interface FeedbackMapper {
    List<Feedback> findList(@Param("userId") Long userId, @Param("status") Integer status);
    Feedback findById(@Param("id") Long id);
    int insert(Feedback feedback);
    int update(Feedback feedback);
    int deleteById(@Param("id") Long id);
}
