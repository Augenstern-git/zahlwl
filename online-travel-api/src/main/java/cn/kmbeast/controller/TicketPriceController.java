package cn.kmbeast.controller;

import cn.kmbeast.common.HoneyLogs;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.TicketPriceQueryDto;
import cn.kmbeast.pojo.entity.TicketPrice;
import cn.kmbeast.service.TicketPriceService;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 价格控制器
 */
@RestController

@RequestMapping("/ticketPrice")
public class TicketPriceController {

    private static final Logger log = LoggerFactory.getLogger(TicketPriceController.class);

    @Resource
    private TicketPriceService ticketPriceService;

    /**
     * 价格新增
     *
     * @param ticketPrice 价格实体
     * @return Result<String>
     */
    
    @PostMapping(value = "/save")
    @ResponseBody
    @HoneyLogs(operation = "新增价格", type = "新增")
    public Result<String> save(@RequestBody TicketPrice ticketPrice) {
        return ticketPriceService.save(ticketPrice);
    }

    /**
     * 价格修改
     *
     * @param ticketPrice 价格实体
     * @return Result<String>
     */
    
    @PutMapping(value = "/update")
    @ResponseBody
    @HoneyLogs(operation = "修改价格", type = "修改")
    public Result<String> update(@RequestBody TicketPrice ticketPrice) {
        return ticketPriceService.update(ticketPrice);
    }

    /**
     * 价格批量删除
     *
     * @param ids 价格ID列表
     * @return Result<String>
     */
    
    @PostMapping(value = "/batchDelete")
    @ResponseBody
    @HoneyLogs(operation = "批量删除价格", type = "批量删除")
    public Result<String> batchDelete(@RequestBody List<Integer> ids) {
        return ticketPriceService.batchDelete(ids);
    }

    /**
     * 价格查询
     *
     * @param dto 查询实体
     * @return Result<List<TicketPrice>>
     */
    
    @PostMapping(value = "/query")
    @ResponseBody
    public Result<List<TicketPrice>> query(@RequestBody TicketPriceQueryDto dto) {
        return ticketPriceService.query(dto);
    }
} 