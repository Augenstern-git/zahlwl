package cn.kmbeast.service;

import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.OrderCreateDto;
import cn.kmbeast.pojo.dto.query.OrderQueryDto;
import cn.kmbeast.pojo.entity.Order;

import java.util.List;

/**
 * 订单服务接口
 */
public interface OrderService {
    /**
     * 创建订单
     *
     * @param order 订单实体
     * @return Result<String>
     */
    Result<String> create(Order order);
    
    /**
     * 创建订单（使用DTO）
     *
     * @param orderCreateDto 订单创建DTO
     * @return Result<String> 返回订单编号
     */
    Result<String> createOrder(OrderCreateDto orderCreateDto);

    /**
     * 更新订单
     *
     * @param order 订单实体
     * @return Result<String>
     */
    Result<String> update(Order order);

    /**
     * 根据ID查询订单
     *
     * @param id 订单ID
     * @return Result<Order>
     */
    Result<Order> getById(Integer id);

    /**
     * 根据订单号查询订单
     *
     * @param orderNo 订单编号
     * @return Result<Order>
     */
    Result<Order> getByOrderNo(String orderNo);

    /**
     * 查询订单列表
     *
     * @param orderQueryDto 订单查询DTO
     * @return 订单列表
     */
    Result<?> query(OrderQueryDto orderQueryDto);

    /**
     * 查询订单详情
     *
     * @param id 订单ID
     * @return 订单详情
     */
    Result<?> detail(Integer id);

    /**
     * 根据订单编号查询订单详情
     *
     * @param orderNo 订单编号
     * @return 订单详情
     */
    Result<?> detailByOrderNo(String orderNo);

    /**
     * 支付订单
     *
     * @param orderNo 订单编号
     * @return Result<String> 返回支付宝支付链接
     */
    Result<String> pay(String orderNo);

    /**
     * 处理支付宝回调
     *
     * @param tradeNo 支付宝交易号
     * @param orderNo 订单编号
     * @param amount 支付金额
     * @return Result<String>
     */
    Result<String> handleAlipayCallback(String tradeNo, String orderNo, String amount);

    /**
     * 取消订单
     *
     * @param orderNo 订单编号
     * @return Result<String>
     */
    Result<String> cancel(String orderNo);

    /**
     * 批量删除订单
     *
     * @param ids 订单ID列表
     * @return Result<String>
     */
    Result<String> batchDelete(List<Integer> ids);
} 