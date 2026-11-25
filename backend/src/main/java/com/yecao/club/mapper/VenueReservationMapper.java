package com.yecao.club.mapper;

import com.yecao.club.entity.VenueReservation;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;

/**
 * 场地预约数据访问接口
 */
public interface VenueReservationMapper {
    List<VenueReservation> findList(@Param("venueId") Long venueId, @Param("userId") Long userId, @Param("status") Integer status);
    VenueReservation findById(@Param("id") Long id);
    int insert(VenueReservation reservation);
    int update(VenueReservation reservation);
    int deleteById(@Param("id") Long id);
    int countTotal();
    /** 检测时间冲突 */
    int countConflict(@Param("venueId") Long venueId, @Param("startTime") Date startTime, @Param("endTime") Date endTime, @Param("excludeId") Long excludeId);
}
