package com.yecao.club.mapper;

import com.yecao.club.entity.EquipmentBorrow;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 器材借用数据访问接口
 */
public interface EquipmentBorrowMapper {
    List<EquipmentBorrow> findList(@Param("equipmentId") Long equipmentId, @Param("userId") Long userId, @Param("status") Integer status);
    EquipmentBorrow findById(@Param("id") Long id);
    int insert(EquipmentBorrow borrow);
    int update(EquipmentBorrow borrow);
    int deleteById(@Param("id") Long id);
    int countTotal();
}
