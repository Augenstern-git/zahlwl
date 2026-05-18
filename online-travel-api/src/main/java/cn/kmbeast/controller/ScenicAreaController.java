package cn.kmbeast.controller;

import cn.kmbeast.aop.Pager;
import cn.kmbeast.common.HoneyLogs;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.ScenicAreaQueryDto;
import cn.kmbeast.pojo.entity.ScenicArea;
import cn.kmbeast.pojo.vo.ScenicAreaDetailVO;
import cn.kmbeast.service.ScenicAreaService;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 景区信息控制器
 */
@RestController
@RequestMapping("/scenicArea")
public class ScenicAreaController {

    private static final Logger log = LoggerFactory.getLogger(ScenicAreaController.class);

    @Resource
    private ScenicAreaService scenicAreaService;

    /**
     * 新增景区
     */
    @PostMapping("/save")
    @HoneyLogs(operation = "景区信息", type = "新增")
    public Result<String> save(@RequestBody ScenicArea scenicArea) {
        return scenicAreaService.save(scenicArea);
    }

    /**
     * 修改景区
     */
    @PutMapping("/update")
    @HoneyLogs(operation = "景区信息", type = "修改")
    public Result<String> update(@RequestBody ScenicArea scenicArea) {
        if (scenicArea.getId() == null) {
            log.error("修改景区信息失败: ID为空");
            return ApiResult.error("景区ID不能为空");
        }
        return scenicAreaService.update(scenicArea);
    }

    /**
     * 批量删除景区
     */
    @PostMapping("/batchDelete")
    @HoneyLogs(operation = "景区信息", type = "批量删除")
    public Result<String> batchDelete(@RequestBody List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            log.error("批量删除景区失败: ID列表为空");
            return ApiResult.error("景区ID列表不能为空");
        }
        return scenicAreaService.batchDelete(ids);
    }

    /**
     * 更新景区信息状态
     * 
     * @param id 景区ID
     * @param status 状态值（0-草稿，1-已发布）
     * @return 操作结果
     */
    @PutMapping("/status/{id}/{status}")
    @HoneyLogs(operation = "景区信息", type = "修改状态")
    public Result<String> updateStatus(@PathVariable Integer id, @PathVariable Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            return ApiResult.error("状态值无效，只能0或1");
        }
        
        if (status == 1) {
            return scenicAreaService.publish(id);
        } else {
            return scenicAreaService.unpublish(id);
        }
    }

    /**
     * 分页查询景区信息
     */
    @Pager
    @PostMapping("/query")
    public Result<List<ScenicArea>> query(@RequestBody ScenicAreaQueryDto dto) {
        return scenicAreaService.query(dto);
    }
    
    /**
     * 根据ID获取景区详情
     * 
     * @param id 景区ID
     * @return 景区详情，包括基本信息和图片列表
     */
    @GetMapping("/detail/{id}")
    public Result<ScenicAreaDetailVO> getDetail(@PathVariable Integer id) {
        if (id == null) {
            return ApiResult.error("景区ID不能为空");
        }
        return scenicAreaService.getDetail(id);
    }
} 
