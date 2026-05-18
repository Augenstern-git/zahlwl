package cn.kmbeast.service;

import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.ScenicAreaQueryDto;
import cn.kmbeast.pojo.entity.ScenicArea;
import cn.kmbeast.pojo.vo.ScenicAreaDetailVO;

import java.util.List;

/**
 * 景区信息服务接口
 */
public interface ScenicAreaService {
    
    /**
     * 新增景区信息
     * 
     * @param scenicArea 景区信息实体
     * @return 操作结果
     */
    Result<String> save(ScenicArea scenicArea);
    
    /**
     * 更新景区信息
     * 
     * @param scenicArea 景区信息实体
     * @return 操作结果
     */
    Result<String> update(ScenicArea scenicArea);
    
    /**
     * 批量删除景区信息
     * 
     * @param ids 景区ID列表
     * @return 操作结果
     */
    Result<String> batchDelete(List<Integer> ids);
    
    /**
     * 发布景区信息
     * 
     * @param id 景区ID
     * @return 操作结果
     */
    Result<String> publish(Integer id);
    
    /**
     * 取消发布景区信息（设为草稿）
     * 
     * @param id 景区ID
     * @return 操作结果
     */
    Result<String> unpublish(Integer id);
    
    /**
     * 查询景区信息
     * 
     * @param dto 查询条件
     * @return 景区信息列表
     */
    Result<List<ScenicArea>> query(ScenicAreaQueryDto dto);
    
    /**
     * 根据ID获取景区详情
     * 
     * @param id 景区ID
     * @return 景区详情，包括基本信息和图片列表
     */
    Result<ScenicAreaDetailVO> getDetail(Integer id);
} 