package cn.kmbeast.service;

import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.ScenicStrategyQueryDto;
import cn.kmbeast.pojo.entity.ScenicStrategy;
import cn.kmbeast.pojo.vo.ScenicStrategyListVO;
import cn.kmbeast.pojo.vo.ScenicStrategyVO;

import java.util.List;

public interface ScenicStrategyService {

    Result<Void> save(ScenicStrategy scenicStrategy);

    Result<Void> update(ScenicStrategy scenicStrategy);

    Result<Void> batchDelete(List<Integer> ids);
    
    /**
     * 根据景区ID批量删除攻略
     * 
     * @param scenicIds 景区ID列表
     * @return Result<Void>
     */
    Result<Void> batchDeleteByScenicIds(List<Integer> scenicIds);

    Result<List<ScenicStrategyVO>> query(ScenicStrategyQueryDto dto);

    /**
     * 景点攻略审核
     *
     * @param id 攻略ID
     * @param auditStatus 审核状态：1-通过，2-不通过
     * @param auditReason 审核不通过原因（当审核不通过时必填）
     * @return Result<Void>
     */
    Result<Void> audit(Integer id, Integer auditStatus, String auditReason);

    Result<List<ScenicStrategyListVO>> queryList(ScenicStrategyQueryDto dto);


}
