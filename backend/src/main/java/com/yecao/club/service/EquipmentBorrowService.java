package com.yecao.club.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yecao.club.common.PageResult;
import com.yecao.club.entity.Equipment;
import com.yecao.club.entity.EquipmentBorrow;
import com.yecao.club.mapper.EquipmentBorrowMapper;
import com.yecao.club.mapper.EquipmentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class EquipmentBorrowService {

    @Autowired
    private EquipmentBorrowMapper equipmentBorrowMapper;
    @Autowired
    private EquipmentMapper equipmentMapper;

    public PageResult<EquipmentBorrow> findList(Integer pageNum, Integer pageSize, Long equipmentId, Long userId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<EquipmentBorrow> list = equipmentBorrowMapper.findList(equipmentId, userId, status);
        return new PageResult<>(new PageInfo<>(list).getTotal(), list);
    }

    public EquipmentBorrow findById(Long id) {
        return equipmentBorrowMapper.findById(id);
    }

    /**
     * 新增借用申请（校验可用数量）
     */
    @Transactional
    public void insert(EquipmentBorrow borrow) {
        Equipment equipment = equipmentMapper.findById(borrow.getEquipmentId());
        if (equipment == null) {
            throw new RuntimeException("器材不存在");
        }
        if (equipment.getAvailableCount() < borrow.getBorrowCount()) {
            throw new RuntimeException("可用数量不足，当前可用: " + equipment.getAvailableCount());
        }
        borrow.setCreateTime(new Date());
        borrow.setUpdateTime(new Date());
        equipmentBorrowMapper.insert(borrow);
    }

    /**
     * 更新借用状态（含库存同步）
     * status: 0-待审核, 1-借用中(已通过), 2-已归还, 3-已拒绝
     */
    @Transactional
    public void update(EquipmentBorrow borrow) {
        EquipmentBorrow old = equipmentBorrowMapper.findById(borrow.getId());
        if (old == null) {
            throw new RuntimeException("借用记录不存在");
        }
        Integer newStatus = borrow.getStatus();
        Integer oldStatus = old.getStatus();

        if (newStatus != null && newStatus == 1 && oldStatus == 0) {
            int rows = equipmentMapper.decreaseAvailable(old.getEquipmentId(), old.getBorrowCount());
            if (rows == 0) {
                throw new RuntimeException("器材可用数量不足，无法通过审批");
            }
        }

        if (newStatus != null && newStatus == 2 && oldStatus == 1) {
            borrow.setActualReturnTime(new Date());
            equipmentMapper.increaseAvailable(old.getEquipmentId(), old.getBorrowCount());
        }

        borrow.setUpdateTime(new Date());
        equipmentBorrowMapper.update(borrow);
    }

    @Transactional
    public void deleteById(Long id) {
        EquipmentBorrow old = equipmentBorrowMapper.findById(id);
        if (old != null && old.getStatus() == 1) {
            equipmentMapper.increaseAvailable(old.getEquipmentId(), old.getBorrowCount());
        }
        equipmentBorrowMapper.deleteById(id);
    }

    public int countTotal() {
        return equipmentBorrowMapper.countTotal();
    }
}
