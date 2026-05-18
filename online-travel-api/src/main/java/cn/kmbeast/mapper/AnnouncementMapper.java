package cn.kmbeast.mapper;

import cn.kmbeast.pojo.dto.query.extend.AnnouncementQueryDto;
import cn.kmbeast.pojo.entity.Announcement;
import cn.kmbeast.pojo.vo.AnnouncementVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 公告持久化接口
 */
@Mapper
public interface AnnouncementMapper {

    void save(Announcement announcement);

    void update(Announcement announcement);

    void batchDelete(@Param(value = "ids") List<Integer> ids);

    List<AnnouncementVO> query(AnnouncementQueryDto dto);

    Integer queryCount(AnnouncementQueryDto dto);

} 