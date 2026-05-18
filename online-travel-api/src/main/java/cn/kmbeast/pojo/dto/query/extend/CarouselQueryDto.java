package cn.kmbeast.pojo.dto.query.extend;

import cn.kmbeast.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 轮播图查询实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CarouselQueryDto extends QueryDto {

    /**
     * 轮播图ID
     */
    private Integer id;
    
    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
} 