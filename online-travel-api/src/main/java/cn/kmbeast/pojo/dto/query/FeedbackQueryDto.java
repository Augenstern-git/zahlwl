package cn.kmbeast.pojo.dto.query;

import cn.kmbeast.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 意见反馈查询DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FeedbackQueryDto extends QueryDto {
    
    /**
     * 反馈标题（模糊查询）
     */
    private String title;
} 