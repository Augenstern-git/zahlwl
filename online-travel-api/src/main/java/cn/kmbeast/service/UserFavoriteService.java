package cn.kmbeast.service;

import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.entity.UserFavorite;
import cn.kmbeast.pojo.vo.UserFavoriteVO;

import java.util.List;

/**
 * 用户收藏服务接口
 */
public interface UserFavoriteService {
    
    /**
     * 添加收藏
     * 
     * @param userId 用户ID
     * @param scenicAreaId 景区ID
     * @return 操作结果
     */
    Result<String> addFavorite(Integer userId, Integer scenicAreaId);
    
    /**
     * 取消收藏
     * 
     * @param userId 用户ID
     * @param scenicAreaId 景区ID
     * @return 操作结果
     */
    Result<String> cancelFavorite(Integer userId, Integer scenicAreaId);
    
    /**
     * 查询用户收藏的景区列表
     * 
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 收藏列表
     */
    Result<List<UserFavoriteVO>> queryUserFavorites(Integer userId, Integer pageNum, Integer pageSize);
    
    /**
     * 检查用户是否已收藏景区
     * 
     * @param userId 用户ID
     * @param scenicAreaId 景区ID
     * @return 是否已收藏
     */
    Result<Boolean> checkUserFavorite(Integer userId, Integer scenicAreaId);
} 