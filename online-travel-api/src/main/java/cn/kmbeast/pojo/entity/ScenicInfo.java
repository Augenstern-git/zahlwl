package cn.kmbeast.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 资讯信息实体
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScenicInfo {

    /**
     * 资讯id
     */
    private Integer id;

    /**
     * 封面
     */
    private String cover;

    /**
     * 资讯标题
     */
    private String infoTitle;

    /**
     * 文章摘要
     */
    private String infoAbstract;

    /**
     * 作者
     */
    private String author;

    /**
     * 浏览量/阅读
     */
    private Integer pageview;

    /**
     * 文章来源
     */
    private String source;

    /**
     * 文章内容
     */
    private String content;

    /**
     * 创建时间
     */
    private LocalDateTime createtime;

    /**
     * 发布状态(0为未发布，1为已发布，默认1)
     */
    private Integer infoStatus;

    /**
     * 资讯分类id
     */
    private Integer infoTypeId;
} 