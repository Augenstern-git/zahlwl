package cn.kmbeast.pojo.dto.query.extend;

import cn.kmbeast.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ScenicStrategyQueryDto extends QueryDto {
    /**
     * 用户ID
     */
    private Integer userId;
    
    /**
     * 景点ID
     */
    private Integer scenicId;
    
    /**
     * 标题
     */
    private String title;
    
    /**
     * 审核状态：0-待审核，1-审核通过，2-审核不通过
     */
    private Integer auditStatus;
}
