package cn.kmbeast.controller;

import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.vo.OrderStatisticsVO;
import cn.kmbeast.pojo.vo.ScenicStatisticsVO;
import cn.kmbeast.pojo.vo.UserStatisticsVO;
import cn.kmbeast.service.ViewsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 可视化接口
 */
@RestController
@RequestMapping(value = "/views")
public class ViewsController {

    @Resource
    private ViewsService viewsService;



    /**
     * 获取订单统计数据
     *
     * @return 订单统计数据
     */
    @GetMapping("/order/statistics")
    public Result<OrderStatisticsVO> getOrderStatistics() {
        return viewsService.getOrderStatistics();
    }

    /**
     * 获取用户统计数据
     *
     * @return 用户统计数据
     */
    @GetMapping("/user/statistics")
    public Result<UserStatisticsVO> getUserStatistics() {
        return viewsService.getUserStatistics();
    }

    /**
     * 获取景区统计数据
     *
     * @return 景区统计数据
     */
    @GetMapping("/scenic/statistics")
    public Result<ScenicStatisticsVO> getScenicStatistics() {
        return viewsService.getScenicStatistics();
    }
}
