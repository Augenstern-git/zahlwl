package cn.kmbeast.service;

import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.ScenicInfoCategoryQueryDto;
import cn.kmbeast.pojo.entity.ScenicInfoCategory;

import java.util.List;

/**
 * 景点分类业务接口
 */
public interface ScenicInfoCategoryService {

    /**
     * 新增分类
     */
    Result<String> save(ScenicInfoCategory scenicInfoCategory);

    /**
     * 修改分类
     */
    Result<String> update(ScenicInfoCategory scenicInfoCategory);

    /**
     * 批量删除分类
     */
    Result<String> batchDelete(List<Integer> ids);

    /**
     * 查询分类列表
     */
    Result<List<ScenicInfoCategory>> query(ScenicInfoCategoryQueryDto dto);

    /**
     * 检查分类是否被资讯信息使用
     */
    Result<String> checkCategoryUsed(Integer categoryId);
}