package cn.kmbeast.mapper;

import cn.kmbeast.pojo.entity.UserFavorite;
import cn.kmbeast.pojo.vo.UserFavoriteVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户收藏持久化接口
 */
@Mapper
public interface UserFavoriteMapper {
    
    /**
     * 添加收藏
     * 
     * @param userFavorite 用户收藏实体
     */
    void save(UserFavorite userFavorite);
    
    /**
     * 取消收藏
     * 
     * @param id 收藏ID
     */
    void delete(@Param("id") Integer id);
    
    /**
     * 取消收藏（通过用户ID和景区ID）
     * 
     * @param userId 用户ID
     * @param scenicAreaId 景区ID
     * @param type 收藏类型：1-景区，2-攻略
     */
    void deleteByUserIdAndScenicAreaId(@Param("userId") Integer userId, @Param("scenicAreaId") Integer scenicAreaId, @Param("type") Integer type);
    
    /**
     * 查询用户收藏的景区列表
     * 
     * @param userId 用户ID
     * @param type 收藏类型：1-景区，2-攻略
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 收藏列表
     */
    List<UserFavoriteVO> queryByUserId(@Param("userId") Integer userId, @Param("type") Integer type, @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    /**
     * 查询用户收藏的景区总数
     * 
     * @param userId 用户ID
     * @param type 收藏类型：1-景区，2-攻略
     * @return 收藏总数
     */
    Integer countByUserId(@Param("userId") Integer userId, @Param("type") Integer type);
    
    /**
     * 检查用户是否已收藏景区
     * 
     * @param userId 用户ID
     * @param scenicAreaId 景区ID
     * @param type 收藏类型：1-景区，2-攻略
     * @return 收藏记录
     */
    UserFavorite checkFavorite(@Param("userId") Integer userId, @Param("scenicAreaId") Integer scenicAreaId, @Param("type") Integer type);
} 