package cn.kmbeast.pojo.dto.query.extend;

import cn.kmbeast.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 资讯信息查询Dto类
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ScenicInfoQueryDto extends QueryDto {
    /**
     * 资讯标题
     */
    private String infoTitle;

    /**
     * 资讯分类id
     */
    private Integer infoTypeId;

    /**
     * 是否发布
     */
    private Integer infoStatus;
} 