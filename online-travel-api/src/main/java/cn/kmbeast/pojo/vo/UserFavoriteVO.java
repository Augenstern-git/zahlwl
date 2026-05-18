package cn.kmbeast.pojo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户收藏视图对象
 * 用于返回给前端展示用户收藏的景区信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserFavoriteVO {
    
    /**
     * 收藏ID
     */
    private Integer id;
    
    /**
     * 景区ID
     */
    private Integer scenicAreaId;
    
    /**
     * 景区名称
     */
    private String name;
    
    /**
     * 景区封面图
     */
    private String cover;
    
    /**
     * 景区地址
     */
    private String address;
    
    /**
     * 景区类型
     */
    private String type;
    
    /**
     * 景区等级
     */
    private String level;
    
    /**
     * 景区描述
     */
    private String description;
    
    /**
     * 收藏时间
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime collectTime;
} 