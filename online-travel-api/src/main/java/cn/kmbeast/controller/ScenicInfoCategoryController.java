package cn.kmbeast.controller;

import cn.kmbeast.common.HoneyLogs;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.ScenicInfoCategoryQueryDto;
import cn.kmbeast.pojo.entity.ScenicInfoCategory;
import cn.kmbeast.service.ScenicInfoCategoryService;


import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 资讯分类控制器
 */
@RestController
@RequestMapping("/scenicInfoCategory")
public class ScenicInfoCategoryController {

    @Resource
    private ScenicInfoCategoryService scenicInfoCategoryService;

    /**
     * 新增分类
     *
     * @param scenicInfoCategory 分类实体
     * @return Result<String>
     */
    @PostMapping("/save")
    @HoneyLogs(operation = "资讯分类", type = "新增")
    public Result<String> save(@RequestBody ScenicInfoCategory scenicInfoCategory) {
        return scenicInfoCategoryService.save(scenicInfoCategory);
    }

    /**
     * 修改分类
     *
     * @param scenicInfoCategory 分类实体
     * @return Result<String>
     */
    @PostMapping("/update")
    @HoneyLogs(operation = "资讯分类", type = "修改")
    public Result<String> update(@RequestBody ScenicInfoCategory scenicInfoCategory) {
        return scenicInfoCategoryService.update(scenicInfoCategory);
    }

    /**
     * 批量删除分类
     *
     * @param ids 分类ID列表
     * @return Result<String>
     */
    @PostMapping("/batchDelete")
    @HoneyLogs(operation = "资讯分类", type = "批量删除")
    public Result<String> batchDelete(@RequestBody List<Integer> ids) {
        return scenicInfoCategoryService.batchDelete(ids);
    }

    /**
     * 查询分类列表
     *
     * @param dto 查询实体
     * @return Result<List<ScenicInfoCategory>>
     */
    @PostMapping("/query")
    public Result<List<ScenicInfoCategory>> query(@RequestBody ScenicInfoCategoryQueryDto dto) {
        return scenicInfoCategoryService.query(dto);
    }

    /**
     * 检查分类是否被资讯信息使用
     *
     * @param categoryId 分类ID
     * @return Result<String>
     */
    @GetMapping("/checkCategoryUsed")
    public Result<String> checkCategoryUsed(@RequestParam Integer categoryId) {
        return scenicInfoCategoryService.checkCategoryUsed(categoryId);
    }
}
