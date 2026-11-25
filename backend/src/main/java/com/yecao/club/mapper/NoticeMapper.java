package com.yecao.club.mapper;

import com.yecao.club.entity.Notice;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 公告数据访问接口
 */
public interface NoticeMapper {
    List<Notice> findList(@Param("title") String title, @Param("type") String type, @Param("status") Integer status);
    Notice findById(@Param("id") Long id);
    int insert(Notice notice);
    int update(Notice notice);
    int deleteById(@Param("id") Long id);
}
