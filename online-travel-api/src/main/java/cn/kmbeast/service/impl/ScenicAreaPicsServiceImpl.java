package cn.kmbeast.service.impl;

import cn.kmbeast.pojo.entity.ScenicAreaPics;
import cn.kmbeast.mapper.ScenicAreaPicsMapper;
import cn.kmbeast.service.IScenicAreaPicsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class ScenicAreaPicsServiceImpl implements IScenicAreaPicsService {

    @Resource
    private ScenicAreaPicsMapper scenicAreaPicsMapper;

    @Override
    @Transactional
    public boolean save(ScenicAreaPics scenicAreaPics) {
        int result = scenicAreaPicsMapper.save(scenicAreaPics);
        return result > 0;
    }

    @Override
    @Transactional
    public boolean batchDelete(List<Integer> ids) {
        int result = scenicAreaPicsMapper.batchDelete(ids);
        return result > 0;
    }

    @Override
    @Transactional
    public boolean batchUpdate(List<ScenicAreaPics> scenicAreaPicsList) {
        int result = scenicAreaPicsMapper.batchUpdate(scenicAreaPicsList);
        return result > 0;
    }

    @Override
    public List<ScenicAreaPics> query(Integer scenicAreaId, Integer current, Integer size) {
        int offset = (current - 1) * size;
        return scenicAreaPicsMapper.query(scenicAreaId, offset, size);
    }

    @Override
    public List<ScenicAreaPics> getByScenicAreaId(Integer scenicAreaId) {
        return scenicAreaPicsMapper.getByScenicAreaId(scenicAreaId);
    }

    @Override
    public ScenicAreaPics getOneByScenicAreaId(Integer scenicAreaId) {
        return scenicAreaPicsMapper.getOneByScenicAreaId(scenicAreaId);
    }
    
    @Override
    @Transactional
    public boolean saveOrUpdate(ScenicAreaPics scenicAreaPics) {
        if (scenicAreaPics.getScenicAreaId() == null) {
            return false;
        }
        
        // 查询是否已存在该景区的图片记录
        ScenicAreaPics existingRecord = getOneByScenicAreaId(scenicAreaPics.getScenicAreaId());
        
        if (existingRecord == null) {
            // 不存在记录，直接保存
            return save(scenicAreaPics);
        } else {
            // 已存在记录，合并图片URL列表并更新
            
            // 获取现有图片URL列表
            List<String> existingUrls = existingRecord.getPicUrl();
            if (existingUrls == null) {
                existingUrls = new ArrayList<>();
            }
            
            // 获取新上传的图片URL列表
            List<String> newUrls = scenicAreaPics.getPicUrl();
            if (newUrls != null && !newUrls.isEmpty()) {
                // 合并两个列表，添加新图片URL
                existingUrls.addAll(newUrls);
            }
            
            // 更新记录
            existingRecord.setPicUrl(existingUrls);
            
            // 如果有新的描述，也更新描述
            if (scenicAreaPics.getDescription() != null && !scenicAreaPics.getDescription().isEmpty()) {
                existingRecord.setDescription(scenicAreaPics.getDescription());
            }
            
            int result = scenicAreaPicsMapper.update(existingRecord);
            return result > 0;
        }
    }
} 