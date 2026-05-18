package cn.kmbeast.pojo.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 景区图片实体类
 */
@Data
public class ScenicAreaPics implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
     * 景区ID
     */
    private Integer scenicAreaId;

    /**
     * 图片URL列表（JSON格式存储）
     */
    @JsonProperty("picUrl")
    private List<String> picUrl;

    /**
     * 图片描述
     */
    private String description;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
} 