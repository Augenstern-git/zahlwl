package cn.kmbeast.mapper;

import cn.kmbeast.pojo.dto.query.extend.ScenicInfoCategoryQueryDto;
import cn.kmbeast.pojo.entity.ScenicInfoCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 景点分类持久化接口
 */
@Mapper
public interface ScenicInfoCategoryMapper {

    void save(ScenicInfoCategory scenicInfoCategory);

    void update(ScenicInfoCategory scenicInfoCategory);

    void batchDelete(@Param(value = "ids") List<Integer> ids);

    List<ScenicInfoCategory> query(ScenicInfoCategoryQueryDto dto);

    Integer queryCount(ScenicInfoCategoryQueryDto dto);

    /**
     * 检查分类是否被资讯信息使用
     *
     * @param categoryId 分类ID
     * @return 使用该分类的资讯信息数量
     */
    Integer checkCategoryUsed(@Param("categoryId") Integer categoryId);
}