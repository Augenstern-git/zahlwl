package cn.kmbeast.service.impl;

import cn.kmbeast.mapper.CarouselMapper;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.CarouselQueryDto;
import cn.kmbeast.pojo.entity.Carousel;
import cn.kmbeast.service.CarouselService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 轮播图服务实现类
 */
@Service
public class CarouselServiceImpl implements CarouselService {

    @Resource
    private CarouselMapper carouselMapper;

    /**
     * 新增轮播图
     *
     * @param carousel 轮播图实体
     * @return Result<String>
     */
    @Override
    public Result<String> save(Carousel carousel) {
        if (carousel == null) {
            return ApiResult.error("参数错误");
        }
        carouselMapper.save(carousel);
        return ApiResult.success("新增成功");
    }

    /**
     * 修改轮播图
     *
     * @param carousel 轮播图实体
     * @return Result<String>
     */
    @Override
    public Result<String> update(Carousel carousel) {
        if (carousel == null || carousel.getId() == null) {
            return ApiResult.error("参数错误");
        }
        carouselMapper.update(carousel);
        return ApiResult.success("修改成功");
    }

    /**
     * 批量删除轮播图
     *
     * @param ids 轮播图ID列表
     * @return Result<String>
     */
    @Override
    public Result<String> batchDelete(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return ApiResult.error("参数错误");
        }
        
        carouselMapper.batchDelete(ids);
        return ApiResult.success("删除成功");
    }

    /**
     * 查询轮播图列表
     *
     * @param dto 查询实体
     * @return Result<List<Carousel>>
     */
    @Override
    public Result<List<Carousel>> query(CarouselQueryDto dto) {
        List<Carousel> list = carouselMapper.query(dto);
        Integer total = carouselMapper.queryCount(dto);
        return ApiResult.success(list, total);
    }
    
    /**
     * 查询前台展示的轮播图列表
     *
     * @return Result<List<Carousel>>
     */
    @Override
    public Result<List<Carousel>> queryFrontList() {
        List<Carousel> list = carouselMapper.queryFrontList();
        return ApiResult.success(list);
    }
} 