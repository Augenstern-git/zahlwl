package cn.kmbeast.pojo.dto.query.extend;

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
     * 标题
     */
    private String title;
} 