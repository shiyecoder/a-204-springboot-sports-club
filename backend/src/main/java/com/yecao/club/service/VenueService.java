package com.yecao.club.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yecao.club.common.PageResult;
import com.yecao.club.entity.Venue;
import com.yecao.club.mapper.VenueMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 场地业务逻辑层
 */
@Service
public class VenueService {

    @Autowired
    private VenueMapper venueMapper;

    /**
     * 分页查询场地列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param name 场地名称（模糊查询）
     * @param type 场地类型
     * @param status 状态
     * @return 分页结果
     */
    public PageResult<Venue> findList(Integer pageNum, Integer pageSize, String name, String type, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Venue> list = venueMapper.findList(name, type, status);
        return new PageResult<>(new PageInfo<>(list).getTotal(), list);
    }

    /**
     * 根据ID查询场地
     * @param id 场地ID
     * @return 场地信息
     */
    public Venue findById(Long id) {
        return venueMapper.findById(id);
    }

    /**
     * 新增场地
     * @param venue 场地信息
     */
    public void insert(Venue venue) {
        venue.setCreateTime(new Date());
        venue.setUpdateTime(new Date());
        venueMapper.insert(venue);
    }

    /**
     * 更新场地信息
     * @param venue 场地信息
     */
    public void update(Venue venue) {
        venue.setUpdateTime(new Date());
        venueMapper.update(venue);
    }

    /**
     * 根据ID删除场地
     * @param id 场地ID
     */
    public void deleteById(Long id) {
        venueMapper.deleteById(id);
    }

    /**
     * 统计场地总数
     * @return 场地总数
     */
    public int countTotal() {
        return venueMapper.countTotal();
    }

    /**
     * 按类型统计场地数
     * @return 统计结果列表
     */
    public List<Map<String, Object>> countByType() {
        return venueMapper.countByType();
    }
}
