package cn.kmbeast.mapper;

import cn.kmbeast.pojo.dto.query.extend.TicketPriceQueryDto;
import cn.kmbeast.pojo.entity.TicketPrice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 景区票价持久化接口
 */
@Mapper
public interface TicketPriceMapper {
    void save(TicketPrice ticketPrice);
    void update(TicketPrice ticketPrice);
    void batchDelete(@Param(value = "ids") List<Integer> ids);
    List<TicketPrice> query(TicketPriceQueryDto dto);
    Integer queryCount(TicketPriceQueryDto dto);
} 