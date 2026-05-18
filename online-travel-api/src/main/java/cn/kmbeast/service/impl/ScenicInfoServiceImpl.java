package cn.kmbeast.service.impl;

import cn.kmbeast.mapper.ScenicInfoMapper;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.ScenicInfoQueryDto;
import cn.kmbeast.pojo.entity.ScenicInfo;
import cn.kmbeast.service.ScenicInfoService;
import cn.kmbeast.utils.FilePathUtil;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 资讯信息服务实现类
 */
@Service
public class ScenicInfoServiceImpl implements ScenicInfoService {

    @Resource
    private ScenicInfoMapper scenicInfoMapper;
    
    @Resource
    private FilePathUtil filePathUtil;

    /**
     * 新增资讯
     *
     * @param scenicInfo 资讯实体
     * @return Result<String>
     */
    @Override
    public Result<String> save(ScenicInfo scenicInfo) {
        if (scenicInfo == null) {
            return ApiResult.error("参数错误");
        }
        
        // 确保封面图片路径正确
        if (scenicInfo.getCover() != null && !scenicInfo.getCover().isEmpty()) {
            scenicInfo.setCover(filePathUtil.getFileAccessUrl(scenicInfo.getCover()));
        }
        
        scenicInfo.setCreatetime(LocalDateTime.now());
        scenicInfoMapper.save(scenicInfo);
        return ApiResult.success("新增成功");
    }

    /**
     * 修改资讯
     *
     * @param scenicInfo 资讯实体
     * @return Result<String>
     */
    @Override
    public Result<String> update(ScenicInfo scenicInfo) {
        if (scenicInfo == null || scenicInfo.getId() == null) {
            return ApiResult.error("参数错误");
        }
        
        // 确保封面图片路径正确
        if (scenicInfo.getCover() != null && !scenicInfo.getCover().isEmpty()) {
            scenicInfo.setCover(filePathUtil.getFileAccessUrl(scenicInfo.getCover()));
        }
        
        scenicInfoMapper.update(scenicInfo);
        return ApiResult.success("修改成功");
    }

    /**
     * 批量删除资讯
     *
     * @param ids 资讯ID列表
     * @return Result<String>
     */
    @Override
    public Result<String> batchDelete(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return ApiResult.error("参数错误");
        }
        scenicInfoMapper.batchDelete(ids);
        return ApiResult.success("删除成功");
    }

    /**
     * 查询资讯列表
     *
     * @param dto 查询实体
     * @return Result<List<ScenicInfo>>
     */
    @Override
    public Result<List<ScenicInfo>> query(ScenicInfoQueryDto dto) {
        List<ScenicInfo> list = scenicInfoMapper.query(dto);
        Integer total = scenicInfoMapper.queryCount(dto);
        return ApiResult.success(list, total);
    }

    /**
     * 更新浏览量
     *
     * @param id 资讯ID
     * @return Result<String>
     */
    @Override
    public Result<String> updatePageview(Integer id) {
        if (id == null) {
            return ApiResult.error("参数错误");
        }
        scenicInfoMapper.updatePageview(id);
        return ApiResult.success("更新成功");
    }

    /**
     * 更新发布状态
     *
     * @param id 资讯ID
     * @param infoStatus 发布状态
     * @return Result<String>
     */
    @Override
    public Result<String> updateStatus(Integer id, Integer infoStatus) {
        if (id == null || infoStatus == null) {
            return ApiResult.error("参数错误");
        }
        if (infoStatus != 0 && infoStatus != 1) {
            return ApiResult.error("发布状态参数错误");
        }
        scenicInfoMapper.updateStatus(id, infoStatus);
        return ApiResult.success("更新成功");
    }
} 