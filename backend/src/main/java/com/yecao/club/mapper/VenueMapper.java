package com.yecao.club.mapper;

import com.yecao.club.entity.Venue;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 场地数据访问接口
 */
public interface VenueMapper {
    List<Venue> findList(@Param("name") String name, @Param("type") String type, @Param("status") Integer status);
    Venue findById(@Param("id") Long id);
    int insert(Venue venue);
    int update(Venue venue);
    int deleteById(@Param("id") Long id);
    int countTotal();
    /** 按类型统计场地数 */
    List<Map<String, Object>> countByType();
}
