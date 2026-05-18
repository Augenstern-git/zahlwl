 package cn.kmbeast.pojo.dto.query.extend;

import cn.kmbeast.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 景点分类查询实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ScenicInfoCategoryQueryDto extends QueryDto {

    /**
     * 分类ID
     */
    private Integer id;

    /**
     * 分类名
     */
    private String name;
}