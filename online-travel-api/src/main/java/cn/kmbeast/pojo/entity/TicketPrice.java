package cn.kmbeast.pojo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * 价格实体
 * 用于存储景区的价格信息，包括类型、价格等
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TicketPrice {
    /**
     * 主键ID
     * 自增长，唯一标识
     */
    private Integer id;
    
    /**
     * 景区ID
     * 关联景区信息表，不能为空
     */
    private Integer scenicAreaId;
    
    /**
     * 价格类型
     * 如：成人、儿童、老人等，最大长度50个字符
     */
    private String ticketType;
    
    /**
     * 价格
     * 精确到小数点后两位，单位：元
     */
    private Double price;
    
    /**
     * 数量
     * 票的可用数量，默认为0
     */
    private Integer quantity;
    
    /**
     * 描述
     * 使用说明，最大长度500个字符
     */
    private String description;
    
    /**
     * 封面图片URL
     * 封面图片，最大长度255个字符
     */
    private String coverImage;
    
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