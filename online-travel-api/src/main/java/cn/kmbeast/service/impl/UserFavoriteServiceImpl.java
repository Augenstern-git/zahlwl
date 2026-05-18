package cn.kmbeast.service.impl;

import cn.kmbeast.mapper.UserFavoriteMapper;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.entity.UserFavorite;
import cn.kmbeast.pojo.vo.UserFavoriteVO;
import cn.kmbeast.service.UserFavoriteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用户收藏服务实现类
 */
@Service
public class UserFavoriteServiceImpl implements UserFavoriteService {

    private static final Logger log = LoggerFactory.getLogger(UserFavoriteServiceImpl.class);

    @Resource
    private UserFavoriteMapper userFavoriteMapper;

    /**
     * 添加收藏
     *
     * @param userId 用户ID
     * @param scenicAreaId 景区ID
     * @param type 收藏类型：1-景区，2-攻略
     * @return 操作结果
     */
    @Override
    public Result<String> addFavorite(Integer userId, Integer scenicAreaId) {
        if (userId == null || scenicAreaId == null) {
            return ApiResult.error("参数错误");
        }
        
        // 检查是否已收藏
        UserFavorite existFavorite = userFavoriteMapper.checkFavorite(userId, scenicAreaId, 1);
        if (existFavorite != null) {
            return ApiResult.success("已收藏");
        }
        
        // 添加收藏
        UserFavorite userFavorite = new UserFavorite();
        userFavorite.setUserId(userId);
        userFavorite.setScenicAreaId(scenicAreaId);
        userFavorite.setType(1);
        
        try {
            userFavoriteMapper.save(userFavorite);
            return ApiResult.success("收藏成功");
        } catch (Exception e) {
            log.error("添加收藏失败", e);
            return ApiResult.error("收藏失败，请稍后重试");
        }
    }

    /**
     * 取消收藏
     *
     * @param userId 用户ID
     * @param scenicAreaId 景区ID
     * @param type 收藏类型：1-景区，2-攻略
     * @return 操作结果
     */
    @Override
    public Result<String> cancelFavorite(Integer userId, Integer scenicAreaId) {
        if (userId == null || scenicAreaId == null) {
            return ApiResult.error("参数错误");
        }
        
        try {
            userFavoriteMapper.deleteByUserIdAndScenicAreaId(userId, scenicAreaId, 1);
            return ApiResult.success("取消收藏成功");
        } catch (Exception e) {
            log.error("取消收藏失败", e);
            return ApiResult.error("取消收藏失败，请稍后重试");
        }
    }

    /**
     * 查询用户收藏的景区列表
     *
     * @param userId 用户ID
     * @param type 收藏类型：1-景区，2-攻略
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 收藏列表
     */
    @Override
    public Result<List<UserFavoriteVO>> queryUserFavorites(Integer userId, Integer pageNum, Integer pageSize) {
        if (userId == null) {
            return ApiResult.error("参数错误");
        }
        
        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;
        
        // 查询收藏列表
        List<UserFavoriteVO> favorites = userFavoriteMapper.queryByUserId(userId, 1, offset, pageSize);
        
        // 查询收藏总数
        Integer total = userFavoriteMapper.countByUserId(userId, 1);
        
        return ApiResult.success(favorites, total);
    }

    /**
     * 检查用户是否已收藏景区
     *
     * @param userId 用户ID
     * @param scenicAreaId 景区ID
     * @param type 收藏类型：1-景区，2-攻略
     * @return 是否已收藏
     */
    @Override
    public Result<Boolean> checkUserFavorite(Integer userId, Integer scenicAreaId) {
        if (userId == null || scenicAreaId == null) {
            return ApiResult.error("参数错误");
        }
        
        UserFavorite favorite = userFavoriteMapper.checkFavorite(userId, scenicAreaId, 1);
        return ApiResult.success(favorite != null);
    }
} 