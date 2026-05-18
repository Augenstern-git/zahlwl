package cn.kmbeast.controller;

import cn.kmbeast.aop.Pager;
import cn.kmbeast.common.HoneyLogs;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.ScenicInfoQueryDto;
import cn.kmbeast.pojo.entity.ScenicInfo;
import cn.kmbeast.service.ScenicInfoService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 资讯信息控制器
 */
@RestController
@RequestMapping("/scenicInfo")
public class ScenicInfoController {

    @Resource
    private ScenicInfoService scenicInfoService;

    /**
     * 新增资讯
     */
    @PostMapping("/save")
    @HoneyLogs(operation = "新增资讯", type = "新增")
    public Result<String> save(@RequestBody ScenicInfo scenicInfo) {
        return scenicInfoService.save(scenicInfo);
    }

    /**
     * 修改资讯
     */
    @PutMapping("/update")
    @HoneyLogs(operation = "修改资讯", type = "修改")
    public Result<String> update(@RequestBody ScenicInfo scenicInfo) {
        return scenicInfoService.update(scenicInfo);
    }

    /**
     * 批量删除资讯
     */
    @PostMapping("/batchDelete")
    @HoneyLogs(operation = "批量删除资讯", type = "批量删除")
    public Result<String> batchDelete(@RequestBody List<Integer> ids) {
        return scenicInfoService.batchDelete(ids);
    }

    /**
     * 查询资讯列表
     */
    @Pager
    @PostMapping("/query")
    public Result<List<ScenicInfo>> query(@RequestBody ScenicInfoQueryDto dto) {
        return scenicInfoService.query(dto);
    }

    /**
     * 更新浏览?
     */
    @PutMapping("/pageview/{id}")
    @HoneyLogs(operation = "更新资讯浏览量", type = "修改")
    public Result<String> updatePageview(@PathVariable Integer id) {
        return scenicInfoService.updatePageview(id);
    }

    /**
     * 更新发布状态?
     */
    @PutMapping("/status/{id}/{infoStatus}")
    @HoneyLogs(operation = "更新资讯发布状态", type = "修改")
    public Result<String> updateStatus(@PathVariable Integer id, @PathVariable Integer infoStatus) {
        return scenicInfoService.updateStatus(id, infoStatus);
    }
} 
