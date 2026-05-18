package cn.kmbeast.service;

import cn.kmbeast.pojo.entity.ScenicAreaPics;
import java.util.List;

public interface IScenicAreaPicsService {
    boolean save(ScenicAreaPics scenicAreaPics);
    
    boolean batchDelete(List<Integer> ids);
    
    boolean batchUpdate(List<ScenicAreaPics> scenicAreaPicsList);
    
    List<ScenicAreaPics> query(Integer scenicAreaId, Integer current, Integer size);
    
    List<ScenicAreaPics> getByScenicAreaId(Integer scenicAreaId);
    
    /**
     * 根据景区ID获取单条记录
     * 
     * @param scenicAreaId 景区ID
     * @return 景区图片记录，如果不存在则返回null
     */
    ScenicAreaPics getOneByScenicAreaId(Integer scenicAreaId);
    
    /**
     * 添加或更新景区图片
     * 如果景区ID已存在记录，则在原有记录基础上添加新图片
     * 如果不存在，则创建新记录
     * 
     * @param scenicAreaPics 景区图片信息
     * @return 操作是否成功
     */
    boolean saveOrUpdate(ScenicAreaPics scenicAreaPics);
} 