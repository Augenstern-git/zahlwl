package cn.kmbeast.pojo.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体
 * 用于存储订单信息，包括景点、用户、金额、支付状态等
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    /**
     * 主键ID
     * 自增长，唯一标识
     */
    private Integer id;
    
    /**
     * 订单编号
     * 唯一标识，系统生成
     */
    private String orderNo;
    
    /**
     * 用户ID
     * 关联用户表
     */
    private Integer userId;
    
    /**
     * 景区ID
     * 关联景区表
     */
    private Integer scenicAreaId;
    
    /**
     * 景点名称
     * 冗余字段，方便查询
     */
    private String scenicName;
    
    /**
     * 票价ID
     * 关联票价表
     */
    private Integer ticketPriceId;
    
    /**
     * 票价类型
     * 冗余字段，方便查询
     */
    private String ticketType;
    
    /**
     * 购票数量
     * 购买的票数，默认为1
     */
    private Integer ticketCount;
    
    /**
     * 订单金额
     * 精确到小数点后两位，单位：元
     */
    private BigDecimal amount;
    
    /**
     * 支付时间
     * 支付成功的时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paymentTime;
    
    /**
     * 支付状态
     * 0-未支付，1-已支付，2-已取消
     */
    private Integer paymentStatus;
    
    /**
     * 支付宝交易号
     * 支付宝返回的交易号
     */
    private String alipayTradeNo;
    
    /**
     * 创建时间
     * 记录创建时间，自动生成
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     * 记录最后修改时间，自动更新
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
} 