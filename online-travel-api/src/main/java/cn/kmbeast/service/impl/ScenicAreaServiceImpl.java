package cn.kmbeast.service.impl;

import cn.kmbeast.mapper.ScenicAreaMapper;
import cn.kmbeast.mapper.ScenicAreaPicsMapper;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.ScenicAreaQueryDto;
import cn.kmbeast.pojo.entity.ScenicArea;
import cn.kmbeast.pojo.entity.ScenicAreaPics;
import cn.kmbeast.pojo.vo.ScenicAreaDetailVO;
import cn.kmbeast.service.ScenicAreaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 景区信息服务实现类
 */
@Service
public class ScenicAreaServiceImpl implements ScenicAreaService {

    private static final Logger log = LoggerFactory.getLogger(ScenicAreaServiceImpl.class);

    @Resource
    private ScenicAreaMapper scenicAreaMapper;
    
    @Resource
    private ScenicAreaPicsMapper scenicAreaPicsMapper;

    /**
     * 新增景区信息
     *
     * @param scenicArea 景区信息实体
     * @return Result<String>
     */
    @Override
    public Result<String> save(ScenicArea scenicArea) {
        if (scenicArea == null) {
            return ApiResult.error("参数错误");
        }
        
        // 设置默认状态
        if (scenicArea.getInfoStatus() == null) {
            scenicArea.setInfoStatus(0);
        }
        
        scenicAreaMapper.save(scenicArea);
        return ApiResult.success("新增成功");
    }

    /**
     * 修改景区信息
     *
     * @param scenicArea 景区信息实体
     * @return Result<String>
     */
    @Override
    public Result<String> update(ScenicArea scenicArea) {
        if (scenicArea == null || scenicArea.getId() == null) {
            return ApiResult.error("参数错误");
        }
        
        scenicAreaMapper.update(scenicArea);
        return ApiResult.success("修改成功");
    }

    /**
     * 批量删除景区信息
     *
     * @param ids 景区ID列表
     * @return Result<String>
     */
    @Override
    public Result<String> batchDelete(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return ApiResult.error("参数错误");
        }
        
        // 检查是否有关联数据
        List<Integer> relatedIds = scenicAreaMapper.checkRelatedData(ids);
        if (relatedIds != null && !relatedIds.isEmpty()) {
            return ApiResult.error("ID为" + relatedIds + "的景区存在关联数据，无法删除");
        }
        
        scenicAreaMapper.batchDelete(ids);
        return ApiResult.success("删除成功");
    }

    /**
     * 发布景区信息
     *
     * @param id 景区ID
     * @return Result<String>
     */
    @Override
    public Result<String> publish(Integer id) {
        if (id == null) {
            return ApiResult.error("参数错误");
        }
        
        ScenicArea scenicArea = new ScenicArea();
        scenicArea.setId(id);
        scenicArea.setInfoStatus(1);
        scenicAreaMapper.updateStatus(scenicArea);
        return ApiResult.success("发布成功");
    }

    /**
     * 取消发布景区信息（设为草稿）
     *
     * @param id 景区ID
     * @return Result<String>
     */
    @Override
    public Result<String> unpublish(Integer id) {
        if (id == null) {
            return ApiResult.error("参数错误");
        }
        
        ScenicArea scenicArea = new ScenicArea();
        scenicArea.setId(id);
        scenicArea.setInfoStatus(0);
        scenicAreaMapper.updateStatus(scenicArea);
        return ApiResult.success("取消发布成功");
    }

    /**
     * 查询景区信息
     *
     * @param dto 查询条件
     * @return Result<List<ScenicArea>>
     */
    @Override
    public Result<List<ScenicArea>> query(ScenicAreaQueryDto dto) {
        List<ScenicArea> list = scenicAreaMapper.query(dto);
        Integer total = scenicAreaMapper.queryCount(dto);
        return ApiResult.success(list, total);
    }
    
    /**
     * 根据ID获取景区详情
     *
     * @param id 景区ID
     * @return Result<ScenicAreaDetailVO>
     */
    @Override
    public Result<ScenicAreaDetailVO> getDetail(Integer id) {
        if (id == null) {
            return ApiResult.error("参数错误");
        }
        
        // 查询景区基本信息
        ScenicAreaQueryDto dto = new ScenicAreaQueryDto();
        dto.setId(id);
        List<ScenicArea> scenicAreas = scenicAreaMapper.query(dto);
        if (scenicAreas == null || scenicAreas.isEmpty()) {
            return ApiResult.error("景区不存在");
        }
        
        ScenicArea scenicArea = scenicAreas.get(0);
        
        // 查询景区图片
        List<String> picUrls = new ArrayList<>();
        ScenicAreaPics pics = scenicAreaPicsMapper.getOneByScenicAreaId(id);
        if (pics != null && pics.getPicUrl() != null) {
            picUrls = pics.getPicUrl();
        }
        
        // 构建返回对象
        ScenicAreaDetailVO detailVO = ScenicAreaDetailVO.builder()
                .id(scenicArea.getId())
                .title(scenicArea.getName())
                .mainPic(scenicArea.getCover())
                .pics(picUrls)
                .slogan("") // 暂无对应字段，可根据需要修改
                .openTime(scenicArea.getOpenTime())
                .address(scenicArea.getLocation())
                .description(scenicArea.getDescription())
                .policy("") // 暂无对应字段，可根据需要修改
                .contactPhone(scenicArea.getContactPhone())
                .type(scenicArea.getType())
                .ratingScore(scenicArea.getRatingScore())
                .build();
        
        return ApiResult.success(detailVO);
    }
} 