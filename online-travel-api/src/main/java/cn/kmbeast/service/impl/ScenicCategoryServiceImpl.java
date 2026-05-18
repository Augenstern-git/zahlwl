package cn.kmbeast.service.impl;

import cn.kmbeast.mapper.ScenicAreaMapper;
import cn.kmbeast.mapper.ScenicCategoryMapper;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.ScenicCategoryQueryDto;
import cn.kmbeast.pojo.entity.ScenicCategory;
import cn.kmbeast.service.ScenicCategoryService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 景区分类的业务逻辑实现类
 */
@Service
public class ScenicCategoryServiceImpl implements ScenicCategoryService {

    @Resource
    private ScenicCategoryMapper scenicCategoryMapper;
    
    @Resource
    private ScenicAreaMapper scenicAreaMapper;

    /**
     * 景区分类新增
     *
     * @param scenicCategory 实体
     * @return Result<Void>
     */
    @Override
    public Result<Void> save(ScenicCategory scenicCategory) {
        scenicCategoryMapper.save(scenicCategory);
        return ApiResult.success();
    }

    /**
     * 景区分类修改
     *
     * @param scenicCategory 实体
     * @return Result<Void>
     */
    @Override
    public Result<Void> update(ScenicCategory scenicCategory) {
        scenicCategoryMapper.update(scenicCategory);
        return ApiResult.success();
    }

    /**
     * 景区分类删除
     *
     * @param ids 景点分类ID列表
     * @return Result<Void>
     */
    @Override
    public Result<Void> batchDelete(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return ApiResult.error("请选择要删除的分类");
        }
        
        // 检查每个分类下是否存在景区信息
        List<Integer> canDeleteIds = new ArrayList<>();
        List<String> errorMessages = new ArrayList<>();
        
        for (Integer categoryId : ids) {
            Integer count = scenicAreaMapper.countByCategoryId(categoryId);
            if (count != null && count > 0) {
                // 获取分类名称
                ScenicCategoryQueryDto queryDto = new ScenicCategoryQueryDto();
                queryDto.setId(categoryId);
                List<ScenicCategory> categories = scenicCategoryMapper.query(queryDto);
                
                String categoryName = categories != null && !categories.isEmpty() ? 
                    categories.get(0).getName() : "ID为" + categoryId + "的分类";
                errorMessages.add(categoryName + "下存在" + count + "个景区信息，无法删除");
            } else {
                canDeleteIds.add(categoryId);
            }
        }
        
        // 如果有不能删除的分类，返回错误信息
        if (!errorMessages.isEmpty()) {
            return ApiResult.error(String.join("；", errorMessages));
        }
        
        // 执行删除操作
        if (!canDeleteIds.isEmpty()) {
            scenicCategoryMapper.batchDelete(canDeleteIds);
        }
        
        return ApiResult.success();
    }

    /**
     * 景区分类查询
     *
     * @param dto 查询实体
     * @return Result<ScenicCategory>
     */
    @Override
    public Result<List<ScenicCategory>> query(ScenicCategoryQueryDto dto) {
        Integer totalCount = scenicCategoryMapper.queryCount(dto);
        List<ScenicCategory> result = scenicCategoryMapper.query(dto);
        return ApiResult.success(result, totalCount);
    }
}
