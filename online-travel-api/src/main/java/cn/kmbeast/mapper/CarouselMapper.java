package cn.kmbeast.mapper;

import cn.kmbeast.pojo.dto.query.extend.CarouselQueryDto;
import cn.kmbeast.pojo.entity.Carousel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 轮播图持久化接口
 */
@Mapper
public interface CarouselMapper {

    /**
     * 保存轮播图
     */
    void save(Carousel carousel);

    /**
     * 更新轮播图
     */
    void update(Carousel carousel);

    /**
     * 批量删除轮播图
     */
    void batchDelete(@Param(value = "ids") List<Integer> ids);

    /**
     * 查询轮播图列表
     */
    List<Carousel> query(CarouselQueryDto dto);

    /**
     * 查询轮播图总数
     */
    Integer queryCount(CarouselQueryDto dto);
    
    /**
     * 查询前台展示的轮播图列表（状态为启用的）
     */
    List<Carousel> queryFrontList();
} 