package cn.kmbeast.pojo.dto.query;

import cn.kmbeast.pojo.dto.query.base.QueryDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 订单查询DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OrderQueryDto extends QueryDto {
    /**
     * 订单编号
     */
    private String orderNo;
    
    /**
     * 用户ID
     */
    private Integer userId;
    
    /**
     * 景区ID
     */
    private Integer scenicAreaId;
    
    /**
     * 景点名称（模糊查询）
     */
    private String scenicName;
    
    /**
     * 支付状态
     */
    private Integer paymentStatus;
} 