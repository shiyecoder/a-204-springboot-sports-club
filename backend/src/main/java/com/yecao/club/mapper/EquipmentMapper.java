package com.yecao.club.mapper;

import com.yecao.club.entity.Equipment;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 器材数据访问接口
 */
public interface EquipmentMapper {
    List<Equipment> findList(@Param("name") String name, @Param("type") String type, @Param("status") Integer status);
    Equipment findById(@Param("id") Long id);
    int insert(Equipment equipment);
    int update(Equipment equipment);
    int deleteById(@Param("id") Long id);
    int countTotal();
    /** 减少可用数量 */
    int decreaseAvailable(@Param("id") Long id, @Param("count") Integer count);
    /** 增加可用数量 */
    int increaseAvailable(@Param("id") Long id, @Param("count") Integer count);
}
