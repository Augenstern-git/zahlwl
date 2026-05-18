package cn.kmbeast.service.impl;

import cn.kmbeast.context.LocalThreadHolder;
import cn.kmbeast.mapper.ScenicStrategyMapper;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.ScenicStrategyQueryDto;
import cn.kmbeast.pojo.entity.ScenicStrategy;
import cn.kmbeast.pojo.vo.ScenicStrategyListVO;
import cn.kmbeast.pojo.vo.ScenicStrategyVO;
import cn.kmbeast.service.ScenicStrategyService;
import cn.kmbeast.utils.TextUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 景点攻略的业务逻辑实现类
 */
@Service
public class ScenicStrategyServiceImpl implements ScenicStrategyService {

    @Resource
    private ScenicStrategyMapper scenicStrategyMapper;

    /**
     * 景点攻略新增
     *
     * @param scenicStrategy 实体
     * @return Result<Void>
     */
    @Override
    public Result<Void> save(ScenicStrategy scenicStrategy) {
        // 设置默认值
        scenicStrategy.setAuditStatus(0); // 默认为待审核状态
        scenicStrategy.setCreateTime(LocalDateTime.now());
        // 设置上发布者的用户ID
        scenicStrategy.setUserId(LocalThreadHolder.getUserId());
        scenicStrategyMapper.save(scenicStrategy);
        return ApiResult.success();
    }

    /**
     * 景点攻略修改
     *
     * @param scenicStrategy 实体
     * @return Result<Void>
     */
    @Override
    public Result<Void> update(ScenicStrategy scenicStrategy) {
        scenicStrategyMapper.update(scenicStrategy);
        return ApiResult.success();
    }

    /**
     * 景点攻略删除
     *
     * @param ids 景点攻略ID列表
     * @return Result<Void>
     */
    @Override
    public Result<Void> batchDelete(List<Integer> ids) {
        scenicStrategyMapper.batchDelete(ids);
        return ApiResult.success();
    }
    
    /**
     * 根据景区ID批量删除攻略
     *
     * @param scenicIds 景区ID列表
     * @return Result<Void>
     */
    @Override
    public Result<Void> batchDeleteByScenicIds(List<Integer> scenicIds) {
        if (scenicIds != null && !scenicIds.isEmpty()) {
            scenicStrategyMapper.batchDeleteByScenicIds(scenicIds);
        }
        return ApiResult.success();
    }

    /**
     * 景点攻略查询
     *
     * @param dto 查询实体
     * @return Result<ScenicStrategyVO>
     */
    @Override
    public Result<List<ScenicStrategyVO>> query(ScenicStrategyQueryDto dto) {
        Integer totalCount = scenicStrategyMapper.queryCount(dto);
        List<ScenicStrategyVO> result = scenicStrategyMapper.query(dto);
        return ApiResult.success(result, totalCount);
    }

    /**
     * 景点攻略的审核
     *
     * @param id 景点攻略的ID
     * @return Result<Void>
     */
    @Override
    public Result<Void> audit(Integer id, Integer auditStatus, String auditReason) {
        // 参数校验
        if (id == null) {
            return ApiResult.error("攻略ID不能为空");
        }
        if (auditStatus == null || (auditStatus != 1 && auditStatus != 2)) {
            return ApiResult.error("审核状态不正确");
        }
        if (auditStatus == 2 && StringUtils.isEmpty(auditReason)) {
            return ApiResult.error("审核不通过时，必须填写原因");
        }

        // 查询攻略是否存在
        ScenicStrategyQueryDto queryDto = new ScenicStrategyQueryDto();
        queryDto.setId(id);
        List<ScenicStrategyVO> strategies = scenicStrategyMapper.query(queryDto);
        if (strategies == null || strategies.isEmpty()) {
            return ApiResult.error("攻略不存在");
        }

        // 更新审核状态
        ScenicStrategy updateStrategy = new ScenicStrategy();
        updateStrategy.setId(id);
        updateStrategy.setAuditStatus(auditStatus);
        
        // 审核通过时设置为空字符串，审核不通过时写入审核原因
        if (auditStatus == 1) {
            updateStrategy.setAuditReason("");  // 设置为空字符串而不是null
        } else {
            updateStrategy.setAuditReason(auditReason);
        }
        
        scenicStrategyMapper.update(updateStrategy);
        return ApiResult.success();
    }

    /**
     * 查询攻略列表
     *
     * @param dto 查询参数
     * @return Result<List < ScenicStrategyListVO>>
     */
    @Override
    public Result<List<ScenicStrategyListVO>> queryList(ScenicStrategyQueryDto dto) {
        // 只查询审核通过的攻略
        dto.setAuditStatus(1);
        Integer totalCount = scenicStrategyMapper.queryCount(dto);
        List<ScenicStrategyVO> scenicStrategyVOS = scenicStrategyMapper.query(dto);
        List<ScenicStrategyListVO> scenicStrategyListVOS = new ArrayList<>();
        for (ScenicStrategyVO scenicStrategyVO : scenicStrategyVOS) {
            ScenicStrategyListVO scenicStrategyListVO = new ScenicStrategyListVO();
            // 手动设置所有需要的字段
            scenicStrategyListVO.setId(scenicStrategyVO.getId());
            scenicStrategyListVO.setScenicName(scenicStrategyVO.getScenicName());
            scenicStrategyListVO.setUserName(scenicStrategyVO.getUserName());
            scenicStrategyListVO.setUserAvatar(scenicStrategyVO.getUserAvatar());
            scenicStrategyListVO.setCover(scenicStrategyVO.getCover());
            scenicStrategyListVO.setTitle(scenicStrategyVO.getTitle());
            scenicStrategyListVO.setAuditStatus(scenicStrategyVO.getAuditStatus());
            scenicStrategyListVO.setAuditReason(scenicStrategyVO.getAuditReason());
            scenicStrategyListVO.setCreateTime(scenicStrategyVO.getCreateTime());
            // 处理简要 --- 现在是富文本类型 --- 需要处理
            String detail = TextUtils.extractText(scenicStrategyVO.getContent(), 200);
            scenicStrategyListVO.setDetail(detail);
            scenicStrategyListVOS.add(scenicStrategyListVO);
        }
        return ApiResult.success(scenicStrategyListVOS, totalCount);
    }
}
