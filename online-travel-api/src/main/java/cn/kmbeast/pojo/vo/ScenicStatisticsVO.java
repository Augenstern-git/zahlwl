package cn.kmbeast.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 景区统计数据VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScenicStatisticsVO {
    /**
     * 景区总数
     */
    private Integer totalCount;
    
    /**
     * 景区分类统计
     */
    private Map<String, Integer> categoryCounts;
    
    /**
     * 景区访问量统计
     */
    private List<ScenicVisitData> visits;
    
    /**
     * 景区评分排名
     */
    private List<ScenicRatingData> ratings;
    
    /**
     * 景区访问量数据结构
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScenicVisitData {
        private String name;
        private Integer value;
    }
    
    /**
     * 景区评分数据结构
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScenicRatingData {
        private String name;
        private Float rating;
    }
} 