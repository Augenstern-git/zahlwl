package cn.kmbeast.service.impl;

import cn.kmbeast.utils.OrderNoGenerator;
import cn.kmbeast.mapper.OrderMapper;
import cn.kmbeast.mapper.ScenicAreaMapper;
import cn.kmbeast.mapper.TicketPriceMapper;
import cn.kmbeast.mapper.UserMapper;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.OrderCreateDto;
import cn.kmbeast.pojo.dto.query.OrderQueryDto;
import cn.kmbeast.pojo.dto.query.extend.ScenicAreaQueryDto;
import cn.kmbeast.pojo.dto.query.extend.TicketPriceQueryDto;
import cn.kmbeast.pojo.dto.query.extend.UserQueryDto;
import cn.kmbeast.pojo.entity.Order;
import cn.kmbeast.pojo.entity.ScenicArea;
import cn.kmbeast.pojo.entity.TicketPrice;
import cn.kmbeast.pojo.entity.User;
import cn.kmbeast.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import cn.kmbeast.context.LocalThreadHolder;
import cn.kmbeast.pojo.em.RoleEnum;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.utils.PayUtil;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单服务实现类
 */
@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private ScenicAreaMapper scenicAreaMapper;

    @Resource
    private TicketPriceMapper ticketPriceMapper;

    @Resource
    private OrderNoGenerator orderNoGenerator;
    
    @Resource
    private PayUtil payUtil;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> create(Order order) {
        try {
            // 验证用户是否存在
            User userQuery = new User();
            userQuery.setId(order.getUserId());
            User user = userMapper.getByActive(userQuery);
            if (user == null) {
                return Result.<String>error("用户不存在");
            }

            // 验证景区是否存在
            ScenicAreaQueryDto scenicAreaQueryDto = new ScenicAreaQueryDto();
            scenicAreaQueryDto.setId(order.getScenicAreaId());
            List<ScenicArea> scenicAreas = scenicAreaMapper.query(scenicAreaQueryDto);
            if (scenicAreas == null || scenicAreas.isEmpty()) {
                return Result.<String>error("景区不存在");
            }
            ScenicArea scenicArea = scenicAreas.get(0);

            // 验证票价是否存在
            TicketPriceQueryDto ticketPriceQueryDto = new TicketPriceQueryDto();
            ticketPriceQueryDto.setId(order.getTicketPriceId());
            List<TicketPrice> ticketPrices = ticketPriceMapper.query(ticketPriceQueryDto);
            if (ticketPrices == null || ticketPrices.isEmpty()) {
                return Result.<String>error("票价不存在");
            }
            TicketPrice ticketPrice = ticketPrices.get(0);

            // 设置订单编号
            order.setOrderNo(orderNoGenerator.generate());
            
            // 设置景点名称
            order.setScenicName(scenicArea.getName());

            // 设置票价类型
            order.setTicketType(ticketPrice.getTicketType());
            
            // 设置订单状态为未支付
            order.setPaymentStatus(0);
            
            // 设置创建时间和更新时间
            LocalDateTime now = LocalDateTime.now();
            order.setCreatedAt(now);
            order.setUpdatedAt(now);
            
            // 保存订单
            int result = orderMapper.insert(order);
            if (result > 0) {
                return Result.<String>success(order.getOrderNo(), "操作成功");
            } else {
                return Result.<String>error("订单创建失败");
            }
        } catch (Exception e) {
            log.error("创建订单异常", e);
            return Result.<String>error("创建订单异常: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> createOrder(OrderCreateDto orderCreateDto) {
        try {
            // 验证必填字段
            if (orderCreateDto.getUserId() == null) {
                return Result.<String>error("用户ID不能为空");
            }
            
            if (orderCreateDto.getScenicAreaId() == null) {
                return Result.<String>error("景区ID不能为空");
            }
            
            if (orderCreateDto.getTicketPriceId() == null) {
                return Result.<String>error("票价ID不能为空");
            }
            
            // 验证用户是否存在
            UserQueryDto userQueryDto = new UserQueryDto();
            userQueryDto.setId(orderCreateDto.getUserId());
            List<User> users = userMapper.query(userQueryDto);
            if (users == null || users.isEmpty()) {
                return Result.<String>error("用户不存在");
            }
            User user = users.get(0);

            // 验证景区是否存在
            ScenicAreaQueryDto scenicAreaQueryDto = new ScenicAreaQueryDto();
            scenicAreaQueryDto.setId(orderCreateDto.getScenicAreaId());
            List<ScenicArea> scenicAreas = scenicAreaMapper.query(scenicAreaQueryDto);
            if (scenicAreas == null || scenicAreas.isEmpty()) {
                return Result.<String>error("景区不存在");
            }
            ScenicArea scenicArea = scenicAreas.get(0);

            // 验证票价是否存在
            TicketPriceQueryDto ticketPriceQueryDto = new TicketPriceQueryDto();
            ticketPriceQueryDto.setId(orderCreateDto.getTicketPriceId());
            List<TicketPrice> ticketPrices = ticketPriceMapper.query(ticketPriceQueryDto);
            if (ticketPrices == null || ticketPrices.isEmpty()) {
                return Result.<String>error("票价不存在");
            }
            TicketPrice ticketPrice = ticketPrices.get(0);

            // 验证购票数量
            if (orderCreateDto.getTicketCount() == null || orderCreateDto.getTicketCount() <= 0) {
                orderCreateDto.setTicketCount(1); // 默认购买1张票
            }
            
            // 检查库存是否充足（如果票价有数量限制）
            if (ticketPrice.getQuantity() != null && ticketPrice.getQuantity() > 0) {
                if (orderCreateDto.getTicketCount() > ticketPrice.getQuantity()) {
                    return Result.<String>error("票数不足，当前剩余" + ticketPrice.getQuantity() + "张");
                }
            }

            // 创建订单实体
            Order order = new Order();
            order.setUserId(orderCreateDto.getUserId());
            order.setScenicAreaId(orderCreateDto.getScenicAreaId());
            order.setTicketPriceId(orderCreateDto.getTicketPriceId());
            order.setTicketCount(orderCreateDto.getTicketCount());
            
            // 设置订单编号
            order.setOrderNo(orderNoGenerator.generate());
            
            // 设置景点名称（冗余字段）
            order.setScenicName(scenicArea.getName());
            
            // 设置票价类型（冗余字段）
            order.setTicketType(ticketPrice.getTicketType());
            
            // 设置订单金额
            BigDecimal price = new BigDecimal(ticketPrice.getPrice().toString());
            order.setAmount(price.multiply(new BigDecimal(orderCreateDto.getTicketCount())));
            
            // 设置订单状态为未支付
            order.setPaymentStatus(0);
            
            // 设置创建时间和更新时间
            LocalDateTime now = LocalDateTime.now();
            order.setCreatedAt(now);
            order.setUpdatedAt(now);
            
            // 保存订单
            int result = orderMapper.insert(order);
            if (result > 0) {
                return Result.<String>success(order.getOrderNo(), "操作成功");
            } else {
                return Result.<String>error("订单创建失败");
            }
        } catch (Exception e) {
            log.error("创建订单异常", e);
            return Result.<String>error("创建订单异常: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> update(Order order) {
        try {
            if (order.getId() == null) {
                return Result.<String>error("订单ID不能为空");
            }
            
            // 查询原订单
            Order existingOrder = orderMapper.selectById(order.getId());
            if (existingOrder == null) {
                return Result.<String>error("订单不存在");
            }
            
            // 设置更新时间
            order.setUpdatedAt(LocalDateTime.now());
            
            // 更新订单
            int result = orderMapper.updateById(order);
            if (result > 0) {
                return Result.<String>success("订单更新成功", "操作成功");
            } else {
                return Result.<String>error("订单更新失败");
            }
        } catch (Exception e) {
            log.error("更新订单异常", e);
            return Result.<String>error("更新订单异常: " + e.getMessage());
        }
    }

    @Override
    public Result<Order> getById(Integer id) {
        try {
            if (id == null) {
                return Result.<Order>error("订单ID不能为空");
            }
            
            // 获取当前登录用户ID和角色
            Integer currentUserId = LocalThreadHolder.getUserId();
            Integer currentUserRole = LocalThreadHolder.getRoleId();
            
            Order order = orderMapper.selectById(id);
            if (order == null) {
                return Result.<Order>error("订单不存在");
            }
            
            // 如果不是管理员，且订单不属于当前用户，则拒绝访问
            if (currentUserRole != null && 
                currentUserRole != RoleEnum.ADMIN.getRole() && 
                !order.getUserId().equals(currentUserId)) {
                return Result.<Order>error("无权限查看该订单");
            }
            
            return Result.<Order>success(order, "操作成功");
        } catch (Exception e) {
            log.error("查询订单异常", e);
            return Result.<Order>error("查询订单异常: " + e.getMessage());
        }
    }

    @Override
    public Result<Order> getByOrderNo(String orderNo) {
        try {
            if (!StringUtils.hasText(orderNo)) {
                return Result.<Order>error("订单编号不能为空");
            }
            
            // 获取当前登录用户ID和角色
            Integer currentUserId = LocalThreadHolder.getUserId();
            Integer currentUserRole = LocalThreadHolder.getRoleId();
            
            Order order = orderMapper.selectByOrderNo(orderNo);
            if (order == null) {
                return Result.<Order>error("订单不存在");
            }
            
            // 如果不是管理员，且订单不属于当前用户，则拒绝访问
            if (currentUserRole != null && 
                currentUserRole != RoleEnum.ADMIN.getRole() && 
                !order.getUserId().equals(currentUserId)) {
                return Result.<Order>error("无权限查看该订单");
            }
            
            return Result.<Order>success(order, "操作成功");
        } catch (Exception e) {
            log.error("根据订单号查询订单异常", e);
            return Result.<Order>error("根据订单号查询订单异常: " + e.getMessage());
        }
    }

    @Override
    public Result<?> query(OrderQueryDto dto) {
        try {
            // 获取当前登录用户ID和角色
            Integer currentUserId = LocalThreadHolder.getUserId();
            Integer currentUserRole = LocalThreadHolder.getRoleId();
            
            // 如果是普通用户，强制使用当前用户ID作为查询条件
            // 管理员可以查询所有订单
            if (currentUserRole != null && currentUserRole != RoleEnum.ADMIN.getRole()) {
                // 强制设置为当前用户ID，确保安全
                dto.setUserId(currentUserId);
            }
            
            // 先查询总数
            Integer totalCount = orderMapper.queryCount(dto);
            
            // 再查询分页数据
            List<Order> orders = orderMapper.selectByCondition(dto);
            
            // 返回分页结果
            return ApiResult.success(orders, totalCount);
        } catch (Exception e) {
            log.error("查询订单列表异常", e);
            return ApiResult.error("查询订单列表异常: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> cancel(String orderNo) {
        try {
            if (!StringUtils.hasText(orderNo)) {
                return Result.<String>error("订单编号不能为空");
            }
            
            // 获取当前登录用户ID和角色
            Integer currentUserId = LocalThreadHolder.getUserId();
            Integer currentUserRole = LocalThreadHolder.getRoleId();
            
            Order order = orderMapper.selectByOrderNo(orderNo);
            if (order == null) {
                return Result.<String>error("订单不存在");
            }
            
            // 如果不是管理员，且订单不属于当前用户，则拒绝访问
            if (currentUserRole != null && 
                currentUserRole != RoleEnum.ADMIN.getRole() && 
                !order.getUserId().equals(currentUserId)) {
                return Result.<String>error("无权限取消该订单");
            }
            
            // 检查订单状态
            if (order.getPaymentStatus() != null && order.getPaymentStatus() == 1) {
                return Result.<String>error("订单已支付，无法取消");
            }
            
            // 更新订单状态为已取消
            order.setPaymentStatus(2);
            order.setUpdatedAt(LocalDateTime.now());
            int result = orderMapper.updateById(order);
            
            if (result > 0) {
                return Result.<String>success("订单取消成功", "操作成功");
            } else {
                return Result.<String>error("订单取消失败");
            }
        } catch (Exception e) {
            log.error("取消订单异常", e);
            return Result.<String>error("取消订单异常: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> batchDelete(List<Integer> ids) {
        try {
            if (ids == null || ids.isEmpty()) {
                return Result.<String>error("订单ID列表不能为空");
            }
            
            // 获取当前登录用户ID和角色
            Integer currentUserId = LocalThreadHolder.getUserId();
            Integer currentUserRole = LocalThreadHolder.getRoleId();
            
            // 如果不是管理员，需要验证所有订单是否属于当前用户
            if (currentUserRole != null && currentUserRole != RoleEnum.ADMIN.getRole()) {
                // 查询这些订单
                for (Integer id : ids) {
                    Order order = orderMapper.selectById(id);
                    if (order != null && !order.getUserId().equals(currentUserId)) {
                        return Result.<String>error("无权限删除ID为" + id + "的订单");
                    }
                }
            }
            
            int result = orderMapper.batchDelete(ids);
            if (result > 0) {
                return Result.<String>success("批量删除订单成功", "操作成功");
            } else {
                return Result.<String>error("批量删除订单失败");
            }
        } catch (Exception e) {
            log.error("批量删除订单异常", e);
            return Result.<String>error("批量删除订单异常: " + e.getMessage());
        }
    }

    @Override
    public Result<?> detail(Integer id) {
        try {
            if (id == null) {
                return Result.error("订单ID不能为空");
            }
            
            // 获取当前登录用户ID和角色
            Integer currentUserId = LocalThreadHolder.getUserId();
            Integer currentUserRole = LocalThreadHolder.getRoleId();
            
            Order order = orderMapper.selectById(id);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            // 如果不是管理员，且订单不属于当前用户，则拒绝访问
            if (currentUserRole != null && 
                currentUserRole != RoleEnum.ADMIN.getRole() && 
                !order.getUserId().equals(currentUserId)) {
                return Result.error("无权限查看该订单");
            }
            
            return Result.success(order, "操作成功");
        } catch (Exception e) {
            log.error("查询订单详情异常", e);
            return Result.error("查询订单详情异常: " + e.getMessage());
        }
    }

    @Override
    public Result<?> detailByOrderNo(String orderNo) {
        try {
            if (!StringUtils.hasText(orderNo)) {
                return Result.error("订单编号不能为空");
            }
            
            // 获取当前登录用户ID和角色
            Integer currentUserId = LocalThreadHolder.getUserId();
            Integer currentUserRole = LocalThreadHolder.getRoleId();
            
            Order order = orderMapper.selectByOrderNo(orderNo);
            if (order == null) {
                return Result.error("订单不存在");
            }
            
            // 如果不是管理员，且订单不属于当前用户，则拒绝访问
            if (currentUserRole != null && 
                currentUserRole != RoleEnum.ADMIN.getRole() && 
                !order.getUserId().equals(currentUserId)) {
                return Result.error("无权限查看该订单");
            }
            
            return Result.success(order, "操作成功");
        } catch (Exception e) {
            log.error("根据订单号查询订单详情异常", e);
            return Result.error("根据订单号查询订单详情异常: " + e.getMessage());
        }
    }

    /**
     * 支付订单
     *
     * @param orderNo 订单编号
     * @return Result<String> 返回支付宝支付表单HTML
     */
    @Override
    public Result<String> pay(String orderNo) {
        try {
            // 查询订单
            Order order = orderMapper.selectByOrderNo(orderNo);
            if (order == null) {
                return Result.<String>error("订单不存在");
            }
            
            // 检查订单状态
            if (order.getPaymentStatus() != null && order.getPaymentStatus() == 1) {
                return Result.<String>error("订单已支付，请勿重复支付");
            }
            
            // 调用支付宝接口，生成支付表单
            String subject = "景点门票-" + order.getScenicName();
            String body = "票价类型：" + order.getTicketType() + "，数量：" + order.getTicketCount();
            
            // 调用支付工具类生成支付表单
            String form = payUtil.createPayForm(orderNo, order.getAmount(), subject, body);
            
            return Result.<String>success(form, "支付表单生成成功");
        } catch (Exception e) {
            log.error("支付订单异常", e);
            return Result.<String>error("支付订单异常: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> handleAlipayCallback(String tradeNo, String orderNo, String amount) {
        try {
            if (!StringUtils.hasText(tradeNo) || !StringUtils.hasText(orderNo) || !StringUtils.hasText(amount)) {
                return Result.<String>error("参数不完整");
            }

            // 查询订单
            Order order = orderMapper.selectByOrderNo(orderNo);
            if (order == null) {
                return Result.<String>error("订单不存在");
            }

            // 检查订单状态
            if (order.getPaymentStatus() == 1) {
                return Result.<String>error("订单已支付，请勿重复处理");
            }

            // 验证支付金额
            BigDecimal payAmount = new BigDecimal(amount);
            if (payAmount.compareTo(order.getAmount()) != 0) {
                return Result.<String>error("支付金额不匹配");
            }

            // 更新订单状态
            order.setPaymentStatus(1);
            order.setAlipayTradeNo(tradeNo);
            order.setPaymentTime(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());

            int result = orderMapper.updateById(order);
            if (result > 0) {
                return Result.<String>success("支付成功");
            } else {
                return Result.<String>error("更新订单状态失败");
            }
        } catch (Exception e) {
            log.error("处理支付宝回调异常", e);
            return Result.<String>error("处理支付宝回调异常: " + e.getMessage());
        }
    }
} 