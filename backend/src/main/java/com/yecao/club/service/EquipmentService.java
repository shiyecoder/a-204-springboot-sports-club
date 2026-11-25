package com.yecao.club.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yecao.club.common.PageResult;
import com.yecao.club.entity.Equipment;
import com.yecao.club.mapper.EquipmentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 器材业务逻辑层
 */
@Service
public class EquipmentService {

    @Autowired
    private EquipmentMapper equipmentMapper;

    /**
     * 分页查询器材列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param name 器材名称（模糊查询）
     * @param type 器材类型
     * @param status 状态
     * @return 分页结果
     */
    public PageResult<Equipment> findList(Integer pageNum, Integer pageSize, String name, String type, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Equipment> list = equipmentMapper.findList(name, type, status);
        return new PageResult<>(new PageInfo<>(list).getTotal(), list);
    }

    /**
     * 根据ID查询器材
     * @param id 器材ID
     * @return 器材信息
     */
    public Equipment findById(Long id) {
        return equipmentMapper.findById(id);
    }

    /**
     * 新增器材
     * @param equipment 器材信息
     */
    public void insert(Equipment equipment) {
        equipment.setCreateTime(new Date());
        equipment.setUpdateTime(new Date());
        equipmentMapper.insert(equipment);
    }

    /**
     * 更新器材信息
     * @param equipment 器材信息
     */
    public void update(Equipment equipment) {
        equipment.setUpdateTime(new Date());
        equipmentMapper.update(equipment);
    }

    /**
     * 根据ID删除器材
     * @param id 器材ID
     */
    public void deleteById(Long id) {
        equipmentMapper.deleteById(id);
    }

    /**
     * 统计器材总数
     * @return 器材总数
     */
    public int countTotal() {
        return equipmentMapper.countTotal();
    }
}
