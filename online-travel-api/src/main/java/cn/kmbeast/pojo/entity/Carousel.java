package cn.kmbeast.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 轮播图实体
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Carousel {

    /**
     * 主键ID
     */
    private Integer id;

    /**
     * 轮播图片URL
     */
    private String imageUrl;
    
    /**
     * 是否启用：0-禁用，1-启用
     */
    private Integer status;
} 