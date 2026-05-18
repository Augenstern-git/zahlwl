package cn.kmbeast.pojo.dto;


import lombok.Data;

/**
 * 订单创建DTO
 * 用于接收前端提交的订单信息
 */
@Data

public class OrderCreateDto {

    
    private Integer userId;

    
    private Integer scenicAreaId;

    
    private Integer ticketPriceId;

    
    private Integer ticketCount;
} 