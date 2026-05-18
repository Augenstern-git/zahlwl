package cn.kmbeast.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 订单统计数据VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatisticsVO {
    /**
     * 订单总数
     */
    private Integer totalCount;
    
    /**
     * 订单状态统计
     */
    private Map<String, Integer> statusCounts;
    
    /**
     * 订单趋势数据
     */
    private List<TrendData> trend;
    
    /**
     * 趋势数据结构
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendData {
        private String date;
        private Integer count;
    }
} 