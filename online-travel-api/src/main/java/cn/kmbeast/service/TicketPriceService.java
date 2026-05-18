package cn.kmbeast.service;

import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.TicketPriceQueryDto;
import cn.kmbeast.pojo.entity.TicketPrice;

import java.util.List;

/**
 * 景区价格服务接口
 */
public interface TicketPriceService {
    Result<String> save(TicketPrice ticketPrice);
    Result<String> update(TicketPrice ticketPrice);
    Result<String> batchDelete(List<Integer> ids);
    Result<List<TicketPrice>> query(TicketPriceQueryDto dto);
} 