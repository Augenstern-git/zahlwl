package cn.kmbeast.service;

import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.AnnouncementQueryDto;
import cn.kmbeast.pojo.entity.Announcement;
import cn.kmbeast.pojo.vo.AnnouncementVO;

import java.util.List;

public interface AnnouncementService {

    Result<Void> save(Announcement announcement);

    Result<Void> update(Announcement announcement);

    Result<Void> batchDelete(List<Integer> ids);

    Result<List<AnnouncementVO>> query(AnnouncementQueryDto dto);

} 