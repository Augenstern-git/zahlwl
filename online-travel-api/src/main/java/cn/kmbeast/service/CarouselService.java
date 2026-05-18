package cn.kmbeast.service;

import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.CarouselQueryDto;
import cn.kmbeast.pojo.entity.Carousel;

import java.util.List;

/**
 * 轮播图业务接口
 */
public interface CarouselService {

    /**
     * 新增轮播图
     */
    Result<String> save(Carousel carousel);

    /**
     * 修改轮播图
     */
    Result<String> update(Carousel carousel);

    /**
     * 批量删除轮播图
     */
    Result<String> batchDelete(List<Integer> ids);

    /**
     * 查询轮播图列表
     */
    Result<List<Carousel>> query(CarouselQueryDto dto);
    
    /**
     * 查询前台展示的轮播图列表
     */
    Result<List<Carousel>> queryFrontList();
} 