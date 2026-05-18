package cn.kmbeast.service.impl;

import cn.kmbeast.mapper.ScenicInfoCategoryMapper;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.ScenicInfoCategoryQueryDto;
import cn.kmbeast.pojo.entity.ScenicInfoCategory;
import cn.kmbeast.service.ScenicInfoCategoryService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 景点分类服务实现类
 */
@Service
public class ScenicInfoCategoryServiceImpl implements ScenicInfoCategoryService {

    @Resource
    private ScenicInfoCategoryMapper scenicInfoCategoryMapper;

    /**
     * 新增分类
     *
     * @param scenicInfoCategory 分类实体
     * @return Result<String>
     */
    @Override
    public Result<String> save(ScenicInfoCategory scenicInfoCategory) {
        if (scenicInfoCategory == null) {
            return ApiResult.error("参数错误");
        }
        scenicInfoCategoryMapper.save(scenicInfoCategory);
        return ApiResult.success("新增成功");
    }

    /**
     * 修改分类
     *
     * @param scenicInfoCategory 分类实体
     * @return Result<String>
     */
    @Override
    public Result<String> update(ScenicInfoCategory scenicInfoCategory) {
        if (scenicInfoCategory == null || scenicInfoCategory.getId() == null) {
            return ApiResult.error("参数错误");
        }
        scenicInfoCategoryMapper.update(scenicInfoCategory);
        return ApiResult.success("修改成功");
    }

    /**
     * 批量删除分类
     *
     * @param ids 分类ID列表
     * @return Result<String>
     */
    @Override
    public Result<String> batchDelete(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return ApiResult.error("参数错误");
        }
        
        // 检查每个分类是否被使用
        for (Integer id : ids) {
            Integer count = scenicInfoCategoryMapper.checkCategoryUsed(id);
            if (count > 0) {
                return ApiResult.error("分类ID为 " + id + " 的分类正在被资讯信息使用，无法删除");
            }
        }
        
        scenicInfoCategoryMapper.batchDelete(ids);
        return ApiResult.success("删除成功");
    }

    /**
     * 查询分类列表
     *
     * @param dto 查询实体
     * @return Result<List<ScenicInfoCategory>>
     */
    @Override
    public Result<List<ScenicInfoCategory>> query(ScenicInfoCategoryQueryDto dto) {
        List<ScenicInfoCategory> list = scenicInfoCategoryMapper.query(dto);
        Integer total = scenicInfoCategoryMapper.queryCount(dto);
        return ApiResult.success(list, total);
    }

    /**
     * 检查分类是否被资讯信息使用
     *
     * @param categoryId 分类ID
     * @return Result<String>
     */
    @Override
    public Result<String> checkCategoryUsed(Integer categoryId) {
        if (categoryId == null) {
            return ApiResult.error("参数错误");
        }
        
        Integer count = scenicInfoCategoryMapper.checkCategoryUsed(categoryId);
        if (count > 0) {
            return ApiResult.error("该分类正在被资讯信息使用，无法删除");
        }
        
        return ApiResult.success("该分类可以安全删除");
    }
}