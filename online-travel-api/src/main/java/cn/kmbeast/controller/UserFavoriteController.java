package cn.kmbeast.controller;

import cn.kmbeast.common.HoneyLogs;
import cn.kmbeast.context.LocalThreadHolder;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.vo.UserFavoriteVO;
import cn.kmbeast.service.UserFavoriteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用户收藏控制器
 */
@RestController
@RequestMapping("/userFavorite")
public class UserFavoriteController {

    private static final Logger log = LoggerFactory.getLogger(UserFavoriteController.class);

    @Resource
    private UserFavoriteService userFavoriteService;

    /**
     * 添加收藏
     * 
     * @param scenicAreaId 景区ID
     * @return 操作结果
     */
    @PostMapping("/add")
    @HoneyLogs(operation = "添加收藏", type = "收藏")
    public Result<String> addFavorite(@RequestParam("scenicAreaId") Integer scenicAreaId) {
        // 获取当前登录用户ID
        Integer userId = LocalThreadHolder.getUserId();
        if (userId == null) {
            return ApiResult.error("请先登录");
        }
        
        return userFavoriteService.addFavorite(userId, scenicAreaId);
    }

    /**
     * 取消收藏
     * 
     * @param scenicAreaId 景区ID
     * @return 操作结果
     */
    @PostMapping("/cancel")
    @HoneyLogs(operation = "取消收藏", type = "收藏")
    public Result<String> cancelFavorite(@RequestParam("scenicAreaId") Integer scenicAreaId) {
        // 获取当前登录用户ID
        Integer userId = LocalThreadHolder.getUserId();
        if (userId == null) {
            return ApiResult.error("请先登录");
        }
        
        return userFavoriteService.cancelFavorite(userId, scenicAreaId);
    }

    /**
     * 查询用户收藏列表
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 收藏列表
     */
    @GetMapping("/list")
    public Result<List<UserFavoriteVO>> getUserFavorites(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                        @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        // 获取当前登录用户ID
        Integer userId = LocalThreadHolder.getUserId();
        if (userId == null) {
            return ApiResult.error("请先登录");
        }
        
        return userFavoriteService.queryUserFavorites(userId, pageNum, pageSize);
    }

    /**
     * 检查用户是否已收藏
     * 
     * @param scenicAreaId 景区ID
     * @return 是否已收藏
     */
    @GetMapping("/check")
    public Result<Boolean> checkUserFavorite(@RequestParam("scenicAreaId") Integer scenicAreaId) {
        // 获取当前登录用户ID
        Integer userId = LocalThreadHolder.getUserId();
        if (userId == null) {
            return ApiResult.success(false);
        }
        
        return userFavoriteService.checkUserFavorite(userId, scenicAreaId);
    }
} 