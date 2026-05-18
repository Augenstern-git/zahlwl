package cn.kmbeast.mapper;

import cn.kmbeast.pojo.dto.query.extend.ScenicAreaQueryDto;
import cn.kmbeast.pojo.entity.ScenicArea;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 景区信息持久化接口
 */
@Mapper
public interface ScenicAreaMapper {
    void save(ScenicArea scenicArea);
    void update(ScenicArea scenicArea);
    void batchDelete(@Param(value = "ids") List<Integer> ids);
    List<ScenicArea> query(ScenicAreaQueryDto dto);
    Integer queryCount(ScenicAreaQueryDto dto);
    
    /**
     * 更新景区信息状态
     * 
     * @param scenicArea 包含ID和状态的景区对象
     */
    void updateStatus(ScenicArea scenicArea);
    
    /**
     * 查询指定分类ID下是否存在景区信息
     * 
     * @param categoryId 景区分类ID
     * @return 该分类下的景区数量
     */
    Integer countByCategoryId(@Param("categoryId") Integer categoryId);
    
    /**
     * 检查景区是否有关联的图片
     * 
     * @param scenicAreaId 景区ID
     * @return 关联图片数量
     */
    Integer countPicsByScenicAreaId(@Param("scenicAreaId") Integer scenicAreaId);
    
    /**
     * 检查景区是否有关联的价格
     * 
     * @param scenicAreaId 景区ID
     * @return 关联价格数量
     */
    Integer countPricesByScenicAreaId(@Param("scenicAreaId") Integer scenicAreaId);
    
    /**
     * 批量检查景区是否有关联的图片或价格
     * 
     * @param ids 景区ID列表
     * @return 有关联的景区ID列表
     */
    List<Integer> checkRelatedData(@Param("ids") List<Integer> ids);
} 