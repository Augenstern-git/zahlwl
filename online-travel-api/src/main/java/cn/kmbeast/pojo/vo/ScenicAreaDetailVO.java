package cn.kmbeast.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 景区详情视图对象
 * 用于返回给前端展示景区详细信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScenicAreaDetailVO {
    
    /**
     * 景区ID
     */
    private Integer id;
    
    /**
     * 景区名称
     */
    private String title;
    
    /**
     * 景区主图
     */
    private String mainPic;
    
    /**
     * 景区图片列表
     */
    private List<String> pics;
    
    /**
     * 景区宣传语
     */
    private String slogan;
    
    /**
     * 开放时间
     */
    private String openTime;
    
    /**
     * 景区地址
     */
    private String address;
    
    /**
     * 景区描述
     */
    private String description;
    
    /**
     * 景区政策
     */
    private String policy;
    
    /**
     * 联系电话
     */
    private String contactPhone;
    
    /**
     * 景区类型
     */
    private String type;
    
    /**
     * 景区评分
     */
    private Integer ratingScore;
} 