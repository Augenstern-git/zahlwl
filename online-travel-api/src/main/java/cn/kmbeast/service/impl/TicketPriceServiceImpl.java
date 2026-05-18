package cn.kmbeast.service.impl;

import cn.kmbeast.mapper.TicketPriceMapper;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.TicketPriceQueryDto;
import cn.kmbeast.pojo.entity.TicketPrice;
import cn.kmbeast.service.TicketPriceService;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.List;

/**
 * 景区价格服务实现类
 */
@Service
public class TicketPriceServiceImpl implements TicketPriceService {

    private static final Logger log = LoggerFactory.getLogger(TicketPriceServiceImpl.class);

    @Resource
    private TicketPriceMapper ticketPriceMapper;

    @Override
    public Result<String> save(TicketPrice ticketPrice) {
        if (ticketPrice == null) {
            return ApiResult.error("参数错误");
        }
        
        // 验证必填字段
        if (ticketPrice.getScenicAreaId() == null) {
            log.error("保存价格失败：景区ID不能为空");
            return ApiResult.error("景区ID不能为空");
        }
        
        if (ticketPrice.getTicketType() == null || ticketPrice.getTicketType().trim().isEmpty()) {
            log.error("保存价格失败：价格类型不能为空");
            return ApiResult.error("价格类型不能为空");
        }
        
        if (ticketPrice.getPrice() == null) {
            log.error("保存价格失败：价格不能为空");
            return ApiResult.error("价格不能为空");
        }
        
        if (ticketPrice.getQuantity() == null) {
            log.error("保存价格失败：数量不能为空");
            ticketPrice.setQuantity(0); // 默认设置为0
        }
        
        ticketPriceMapper.save(ticketPrice);
        return ApiResult.success("新增成功");
    }

    @Override
    public Result<String> update(TicketPrice ticketPrice) {
        if (ticketPrice == null || ticketPrice.getId() == null) {
            return ApiResult.error("参数错误");
        }
        
        ticketPriceMapper.update(ticketPrice);
        return ApiResult.success("修改成功");
    }

    @Override
    public Result<String> batchDelete(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return ApiResult.error("参数错误");
        }
        
        ticketPriceMapper.batchDelete(ids);
        return ApiResult.success("删除成功");
    }

    @Override
    public Result<List<TicketPrice>> query(TicketPriceQueryDto dto) {
        List<TicketPrice> list = ticketPriceMapper.query(dto);
        Integer total = ticketPriceMapper.queryCount(dto);
        
        return ApiResult.success(list, total);
    }
} 