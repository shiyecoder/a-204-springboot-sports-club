package com.yecao.club.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yecao.club.common.PageResult;
import com.yecao.club.entity.Banner;
import com.yecao.club.mapper.BannerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 轮播图业务逻辑层
 */
@Service
public class BannerService {

    @Autowired
    private BannerMapper bannerMapper;

    public PageResult<Banner> findList(Integer pageNum, Integer pageSize, String title, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<Banner> list = bannerMapper.findList(title, status);
        return new PageResult<>(new PageInfo<>(list).getTotal(), list);
    }

    public List<Banner> findEnabled() {
        return bannerMapper.findEnabled();
    }

    public Banner findById(Long id) {
        return bannerMapper.findById(id);
    }

    public void insert(Banner banner) {
        banner.setCreateTime(new Date());
        banner.setUpdateTime(new Date());
        bannerMapper.insert(banner);
    }

    public void update(Banner banner) {
        banner.setUpdateTime(new Date());
        bannerMapper.update(banner);
    }

    public void deleteById(Long id) {
        bannerMapper.deleteById(id);
    }
}
