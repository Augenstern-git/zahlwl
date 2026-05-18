package cn.kmbeast.controller;

import cn.kmbeast.common.HoneyLogs;
import cn.kmbeast.pojo.Logs;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.service.LogsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统日志相关接口
 */
@RestController
@RequestMapping("/logs")
public class LogsController {

    @Autowired
    private LogsService logsService;

    /**
     * 删除日志
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        logsService.removeById(id);
        return ApiResult.success();
    }

    /**
     * 批量删除日志
     */
    @DeleteMapping("/delete/batch")
    public Result<Void> batchDelete(@RequestBody List<Integer> ids) {
        logsService.removeBatchByIds(ids);
        return ApiResult.success();
    }

    /**
     * 分页查询日志
     * @param pageNum 当前页码
     * @param pageSize 每页大小
     * @param operation 操作模块
     * @param type 操作类型
     * @param user 操作人
     * @return 分页结果
     */
    @GetMapping("/selectByPage")
    public Result<Object> selectByPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String user) {
        Object pageInfo = logsService.page(pageNum, pageSize, operation, type, user);
        return ApiResult.success(pageInfo);
    }
} 