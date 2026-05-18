package cn.kmbeast.service;

import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.ScenicInfoQueryDto;
import cn.kmbeast.pojo.entity.ScenicInfo;

import java.util.List;

/**
 * 资讯信息业务接口
 */
public interface ScenicInfoService {

    /**
     * 新增资讯
     */
    Result<String> save(ScenicInfo scenicInfo);

    /**
     * 修改资讯
     */
    Result<String> update(ScenicInfo scenicInfo);

    /**
     * 批量删除资讯
     */
    Result<String> batchDelete(List<Integer> ids);

    /**
     * 查询资讯列表
     */
    Result<List<ScenicInfo>> query(ScenicInfoQueryDto dto);

    /**
     * 更新浏览量
     */
    Result<String> updatePageview(Integer id);

    /**
     * 更新发布状态
     */
    Result<String> updateStatus(Integer id, Integer infoStatus);
} 