package cn.kmbeast.mapper;

import cn.kmbeast.pojo.dto.query.OrderQueryDto;
import cn.kmbeast.pojo.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单Mapper接口
 */
@Mapper
public interface OrderMapper {

    /**
     * 插入订单
     *
     * @param order 订单实体
     * @return 影响行数
     */
    int insert(Order order);

    /**
     * 根据ID更新订单
     *
     * @param order 订单实体
     * @return 影响行数
     */
    int updateById(Order order);

    /**
     * 根据ID查询订单
     *
     * @param id 订单ID
     * @return 订单实体
     */
    Order selectById(Integer id);

    /**
     * 根据订单号查询订单
     *
     * @param orderNo 订单编号
     * @return 订单实体
     */
    Order selectByOrderNo(String orderNo);

    /**
     * 根据条件查询订单列表
     *
     * @param dto 查询条件
     * @return 订单列表
     */
    List<Order> selectByCondition(OrderQueryDto dto);

    /**
     * 查询符合条件的订单总数
     *
     * @param dto 查询条件
     * @return 订单总数
     */
    Integer queryCount(OrderQueryDto dto);

    /**
     * 批量删除订单
     *
     * @param ids 订单ID列表
     * @return 影响行数
     */
    int batchDelete(@Param("ids") List<Integer> ids);

    /**
     * 统计指定日期的订单数量
     *
     * @param dateStr 日期字符串，格式为 MM-dd
     * @return 订单数量
     */
    Integer countByDate(@Param("dateStr") String dateStr);
} 