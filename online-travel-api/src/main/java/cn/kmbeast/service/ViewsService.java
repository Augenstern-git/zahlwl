package cn.kmbeast.service;

import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.vo.OrderStatisticsVO;
import cn.kmbeast.pojo.vo.ScenicStatisticsVO;
import cn.kmbeast.pojo.vo.UserStatisticsVO;

import java.util.List;

public interface ViewsService {



    /**
     * 获取订单统计数据
     *
     * @return 订单统计数据
     */
    Result<OrderStatisticsVO> getOrderStatistics();

    /**
     * 获取用户统计数据
     *
     * @return 用户统计数据
     */
    Result<UserStatisticsVO> getUserStatistics();

    /**
     * 获取景区统计数据
     *
     * @return 景区统计数据
     */
    Result<ScenicStatisticsVO> getScenicStatistics();
}
