package cn.kmbeast.mapper;

import cn.kmbeast.pojo.dto.query.extend.ScenicInfoQueryDto;
import cn.kmbeast.pojo.entity.ScenicInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 资讯信息持久化接口
 */
@Mapper
public interface ScenicInfoMapper {

    /**
     * 新增资讯
     */
    void save(ScenicInfo scenicInfo);

    /**
     * 修改资讯
     */
    void update(ScenicInfo scenicInfo);

    /**
     * 批量删除资讯
     */
    void batchDelete(@Param(value = "ids") List<Integer> ids);

    /**
     * 查询资讯列表
     */
    List<ScenicInfo> query(ScenicInfoQueryDto dto);

    /**
     * 查询资讯总数
     */
    Integer queryCount(ScenicInfoQueryDto dto);

    /**
     * 更新浏览量
     */
    void updatePageview(@Param("id") Integer id);

    /**
     * 更新发布状态
     */
    void updateStatus(@Param("id") Integer id, @Param("infoStatus") Integer infoStatus);

    /**
     * 查询指定分类下的资讯数量
     */
    Integer countByCategoryId(@Param("categoryId") Integer categoryId);

    /**
     * 查询指定分类下的资讯信息
     */
    List<Map<String, Object>> queryByCategoryId(@Param("categoryId") Integer categoryId);

    /**
     * 查询所有资讯
     *
     * @return 资讯列表
     */
    List<ScenicInfo> queryAll();
} 