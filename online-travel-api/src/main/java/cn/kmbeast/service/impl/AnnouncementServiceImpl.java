package cn.kmbeast.service.impl;

import cn.kmbeast.mapper.AnnouncementMapper;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.AnnouncementQueryDto;
import cn.kmbeast.pojo.entity.Announcement;
import cn.kmbeast.pojo.vo.AnnouncementVO;
import cn.kmbeast.service.AnnouncementService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 公告的业务逻辑实现类
 */
@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    @Resource
    private AnnouncementMapper announcementMapper;

    /**
     * 公告新增
     *
     * @param announcement 实体
     * @return Result<Void>
     */
    @Override
    public Result<Void> save(Announcement announcement) {
        // 设置创建时间
        announcement.setCreateTime(LocalDateTime.now());
        announcementMapper.save(announcement);
        return ApiResult.success();
    }

    /**
     * 公告修改
     *
     * @param announcement 实体
     * @return Result<Void>
     */
    @Override
    public Result<Void> update(Announcement announcement) {
        announcementMapper.update(announcement);
        return ApiResult.success();
    }

    /**
     * 公告删除
     *
     * @param ids 公告ID列表
     * @return Result<Void>
     */
    @Override
    public Result<Void> batchDelete(List<Integer> ids) {
        announcementMapper.batchDelete(ids);
        return ApiResult.success();
    }

    /**
     * 公告查询
     *
     * @param dto 查询实体
     * @return Result<AnnouncementVO>
     */
    @Override
    public Result<List<AnnouncementVO>> query(AnnouncementQueryDto dto) {
        Integer totalCount = announcementMapper.queryCount(dto);
        List<AnnouncementVO> result = announcementMapper.query(dto);
        return ApiResult.success(result, totalCount);
    }
} 