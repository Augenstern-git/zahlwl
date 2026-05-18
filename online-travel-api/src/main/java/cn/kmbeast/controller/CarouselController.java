package cn.kmbeast.controller;

import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.CarouselQueryDto;
import cn.kmbeast.pojo.entity.Carousel;
import cn.kmbeast.service.CarouselService;


import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 轮播图控制器
 */
@RestController
@RequestMapping("/carousel")

public class CarouselController {

    @Resource
    private CarouselService carouselService;

    /**
     * 新增轮播图
     *
     * @param carousel 轮播图实体
     * @return Result<String>
     */
    @PostMapping("/save")
    
    public Result<String> save(@RequestBody Carousel carousel) {
        return carouselService.save(carousel);
    }

    /**
     * 修改轮播图
     *
     * @param carousel 轮播图实体
     * @return Result<String>
     */
    @PostMapping("/update")
    
    public Result<String> update(@RequestBody Carousel carousel) {
        return carouselService.update(carousel);
    }

    /**
     * 批量删除轮播图
     *
     * @param ids 轮播图ID列表
     * @return Result<String>
     */
    @PostMapping("/batchDelete")
    
    public Result<String> batchDelete(@RequestBody List<Integer> ids) {
        return carouselService.batchDelete(ids);
    }

    /**
     * 查询轮播图列表
     *
     * @param dto 查询实体
     * @return Result<List<Carousel>>
     */
    @PostMapping("/query")
    
    public Result<List<Carousel>> query(@RequestBody CarouselQueryDto dto) {
        return carouselService.query(dto);
    }
    
    /**
     * 查询前台展示的轮播图列表
     *
     * @return Result<List<Carousel>>
     */
    @GetMapping("/queryFrontList")
    
    public Result<List<Carousel>> queryFrontList() {
        return carouselService.queryFrontList();
    }
} 