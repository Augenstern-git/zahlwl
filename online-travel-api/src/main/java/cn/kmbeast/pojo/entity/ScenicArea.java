package cn.kmbeast.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * 景区信息实体
 * 用于存储景区的基本信息，包括名称、位置、描述等
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScenicArea {
    /**
     * 主键ID
     * 自增长，唯一标识
     */
    private Integer id;
    
    /**
     * 景区名称
     * 不能为空，最大长度50个字符
     */
    private String name;
    
    /**
     * 景区位置
     * 详细地址，最大长度200个字符
     */
    private String location;
    
    /**
     * 景区描述
     * 景区详细介绍，支持HTML格式
     */
    private String description;
    
    /**
     * 开放时间
     * 格式：09:00-17:00
     */
    private String openTime;
    
    /**
     * 联系电话
     * 格式：区号-电话号码
     */
    private String contactPhone;
    
    /**
     * 景区分类ID
     * 关联景区分类表
     */
    private Integer categoryId;
    
    /**
     * 景区类型
     * 用于标识景区的特性类型，如"自然风光"、"人文景观"等
     */
    private String type;
    
    /**
     * 景区封面图
     * 景区的封面图片URL，用于列表展示
     */
    private String cover;
    
    /**
     * 景区信息状态
     * 0：草稿
     * 1：已发布
     */
    private Integer infoStatus;

    /**
     * 评分
     * 平均分
     */
    private Integer ratingScore;
    /**
     * 创建时间
     * 记录创建时间，自动生成
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     * 记录最后修改时间，自动更新
     */
    private LocalDateTime updatedAt;


} 