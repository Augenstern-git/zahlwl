package cn.kmbeast.pojo.dto.query.extend;

import cn.kmbeast.pojo.dto.query.base.QueryDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 景区信息查询Dto类
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ScenicAreaQueryDto extends QueryDto {
    private String name;
    private Integer categoryId;
    private String type;
    private Integer infoStatus; // 景区信息状态：0-草稿，1-已发布
    private List<Integer> ids; // 景区ID列表，用于批量查询
} 