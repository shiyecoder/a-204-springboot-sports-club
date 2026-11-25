package com.yecao.club.mapper;

import com.yecao.club.entity.Banner;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 轮播图数据访问接口
 */
public interface BannerMapper {
    List<Banner> findList(@Param("title") String title, @Param("status") Integer status);
    List<Banner> findEnabled();
    Banner findById(@Param("id") Long id);
    int insert(Banner banner);
    int update(Banner banner);
    int deleteById(@Param("id") Long id);
}
