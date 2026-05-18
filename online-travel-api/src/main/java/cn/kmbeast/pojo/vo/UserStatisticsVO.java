package cn.kmbeast.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 用户统计数据VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserStatisticsVO {
    /**
     * 用户总数
     */
    private Integer totalCount;
    
    /**
     * 用户角色统计
     */
    private Map<String, Integer> roleCounts;
    
    /**
     * 最近注册用户数
     */
    private Integer recentRegistrations;
    
    /**
     * 活跃用户数
     */
    private Integer activeUsers;
} 