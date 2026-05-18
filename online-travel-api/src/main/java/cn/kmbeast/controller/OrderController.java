package cn.kmbeast.controller;

import cn.kmbeast.aop.Pager;
import cn.kmbeast.common.HoneyLogs;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.OrderCreateDto;
import cn.kmbeast.pojo.dto.query.OrderQueryDto;
import cn.kmbeast.pojo.entity.Order;
import cn.kmbeast.service.OrderService;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 订单控制器
 */
@RestController

@RequestMapping("/order")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    @Resource
    private OrderService orderService;

    /**
     * 创建订单
     *
     * @param orderCreateDto 订单创建DTO
     * @return 订单编号
     */
    @PostMapping("/create")
    @HoneyLogs(operation = "创建订单", type = "新增")
    public Result<String> create(@Valid @RequestBody OrderCreateDto orderCreateDto) {
        return orderService.createOrder(orderCreateDto);
    }

    /**
     * 查询订单列表
     *
     * @param orderQueryDto 订单查询DTO
     * @return 订单列表
     */
    @GetMapping("/list")
    public Result<?> list(OrderQueryDto orderQueryDto) {
        return orderService.query(orderQueryDto);
    }

    /**
     * 查询订单详情
     *
     * @param id 订单ID
     * @return 订单详情
     */
    @GetMapping("/detail/{id}")
    public Result<?> detail(@PathVariable Integer id) {
        return orderService.detail(id);
    }

    /**
     * 根据订单编号查询订单详情
     *
     * @param orderNo 订单编号
     * @return 订单详情
     */
    @GetMapping("/detailByOrderNo/{orderNo}")
    public Result<?> detailByOrderNo(@PathVariable String orderNo) {
        return orderService.detailByOrderNo(orderNo);
    }

    /**
     * 更新订单
     *
     * @param order 订单实体
     * @return Result<String>
     */
    
    @PutMapping(value = "/update")
    @ResponseBody
    @HoneyLogs(operation = "更新订单", type = "修改")
    public Result<String> update(@RequestBody Order order) {
        return orderService.update(order);
    }

    /**
     * 根据ID查询订单
     *
     * @param id 订单ID
     * @return Result<Order>
     */
    
    @GetMapping(value = "/getById")
    @ResponseBody
    public Result<Order> getById(@RequestParam Integer id) {
        return orderService.getById(id);
    }

    /**
     * 根据订单号查询订单
     *
     * @param orderNo 订单编号
     * @return Result<Order>
     */
    
    @GetMapping(value = "/getByOrderNo")
    @ResponseBody
    public Result<Order> getByOrderNo(@RequestParam String orderNo) {
        return orderService.getByOrderNo(orderNo);
    }

    /**
     * 查询订单列表
     *
     * @param dto 查询条件
     * @return Result<List<Order>>
     */
    
    @PostMapping(value = "/query")
    @ResponseBody
    @Pager
    public Result<List<Order>> query(@RequestBody OrderQueryDto dto) {
        return (Result<List<Order>>) orderService.query(dto);
    }

    /**
     * 取消订单
     *
     * @param orderNo 订单编号
     * @return Result<String>
     */
    
    @PostMapping(value = "/cancel")
    @ResponseBody
    @HoneyLogs(operation = "取消订单", type = "修改")
    public Result<String> cancel(@RequestParam String orderNo) {
        return orderService.cancel(orderNo);
    }

    /**
     * 批量删除订单
     *
     * @param ids 订单ID列表
     * @return Result<String>
     */
    
    @PostMapping(value = "/batchDelete")
    @ResponseBody
    @HoneyLogs(operation = "批量删除订单", type = "批量删除")
    public Result<String> batchDelete(@RequestBody List<Integer> ids) {
        return orderService.batchDelete(ids);
    }
    
    /**
     * 支付订单
     *
     * @param orderNo 订单编号
     * @return Result<String> 返回支付表单HTML
     */
    @GetMapping(value = "/pay")
    @ResponseBody
    @HoneyLogs(operation = "支付订单", type = "支付")
    public Result<String> pay(@RequestParam String orderNo) {
        return orderService.pay(orderNo);
    }

    /**
     * 更新订单支付状态
     * 
     * @param params 参数，包含orderNo, tradeNo和amount
     * @return 操作结果
     */
    @PostMapping("/updatePaymentStatus")
    @HoneyLogs(operation = "更新订单支付状态", type = "修改")
    public Result<String> updatePaymentStatus(@RequestBody Map<String, String> params) {
        log.info("收到更新订单支付状态请求：{}", params);
        
        String orderNo = params.get("orderNo");
        String tradeNo = params.get("tradeNo");
        String amount = params.get("amount");
        
        if (orderNo == null || tradeNo == null || amount == null) {
            return Result.error("参数不完整");
        }
        
        // 调用订单服务处理支付宝回调
        return orderService.handleAlipayCallback(tradeNo, orderNo, amount);
    }
} 