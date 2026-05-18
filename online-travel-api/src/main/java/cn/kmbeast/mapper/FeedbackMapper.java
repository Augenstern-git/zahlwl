package cn.kmbeast.mapper;

import cn.kmbeast.pojo.dto.query.extend.FeedbackQueryDto;
import cn.kmbeast.pojo.entity.Feedback;
import cn.kmbeast.pojo.vo.FeedbackVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 意见反馈持久化接口
 */
@Mapper
public interface FeedbackMapper {
    
    /**
     * 新增意见反馈
     *
     * @param feedback 意见反馈信息
     * @return 影响行数
     */
    int insert(Feedback feedback);
    
    /**
     * 修改意见反馈
     *
     * @param feedback 意见反馈信息
     * @return 影响行数
     */
    int update(Feedback feedback);
    
    /**
     * 根据ID删除意见反馈
     *
     * @param id 意见反馈ID
     * @return 影响行数
     */
    int deleteById(Integer id);
    
    /**
     * 批量删除意见反馈
     *
     * @param ids ID列表
     * @return 影响行数
     */
    void batchDelete(@Param(value = "ids") List<Integer> ids);
    
    /**
     * 根据ID查询意见反馈
     *
     * @param id 意见反馈ID
     * @return 意见反馈信息
     */
    Feedback selectById(Integer id);
    
    /**
     * 查询意见反馈列表
     *
     * @param queryDto 查询条件
     * @return 意见反馈列表
     */
    List<FeedbackVO> query(FeedbackQueryDto dto);
    
    /**
     * 查询意见反馈总数
     *
     * @param queryDto 查询条件
     * @return 总数
     */
    Integer queryCount(FeedbackQueryDto dto);
} 