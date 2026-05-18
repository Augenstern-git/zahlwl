package cn.kmbeast.mapper;

import cn.kmbeast.pojo.entity.ScenicAreaPics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ScenicAreaPicsMapper {
    int save(ScenicAreaPics scenicAreaPics);
    
    int batchDelete(@Param("ids") List<Integer> ids);
    
    int batchUpdate(@Param("list") List<ScenicAreaPics> scenicAreaPicsList);
    
    List<ScenicAreaPics> query(@Param("scenicAreaId") Integer scenicAreaId,
                              @Param("current") Integer current,
                              @Param("size") Integer size);
    
    List<ScenicAreaPics> getByScenicAreaId(@Param("scenicAreaId") Integer scenicAreaId);
    
    /**
     * 根据景区ID查询单条记录
     * 
     * @param scenicAreaId 景区ID
     * @return 景区图片记录
     */
    ScenicAreaPics getOneByScenicAreaId(@Param("scenicAreaId") Integer scenicAreaId);
    
    /**
     * 更新景区图片记录
     * 
     * @param scenicAreaPics 景区图片信息
     * @return 更新的记录数
     */
    int update(ScenicAreaPics scenicAreaPics);
} 