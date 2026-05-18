package cn.kmbeast.controller;

import cn.kmbeast.pojo.entity.ScenicAreaPics;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.service.IScenicAreaPicsService;
import cn.kmbeast.utils.LocalFileUtil;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 景区图片前端控制器
 */
@RestController
@RequestMapping("/scenic/pics")
public class ScenicAreaPicsController {

    @Resource
    private IScenicAreaPicsService scenicAreaPicsService;

    @Resource
    private LocalFileUtil localFileUtil;

    /**
     * 批量上传景区图片
     */
    @PostMapping("/batch/upload")
    public Result<List<String>> batchUpload(
            @RequestParam("scenicAreaId") Integer scenicAreaId,
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(value = "description", required = false) String description) {
        if (scenicAreaId == null) {
            return ApiResult.error("景区ID不能为空");
        }
        if (files == null || files.length == 0) {
            return ApiResult.error("上传文件不能为空");
        }

        try {
            // 保存所有上传的图片
            List<String> uploadedUrls = new ArrayList<>();
            for (MultipartFile file : files) {
                // 验证文件类型
                String contentType = file.getContentType();
                if (contentType == null || !contentType.startsWith("image/")) {
                    return ApiResult.error("只能上传图片文件");
                }

                // 验证文件大小
                if (file.getSize() > 10 * 1024 * 1024) {
                    return ApiResult.error("图片大小不能超过10MB");
                }

                // 上传图片
                String fileUrl = localFileUtil.uploadImage(file);
                uploadedUrls.add(fileUrl);
            }

            // 创建景区图片记录
            ScenicAreaPics scenicAreaPics = new ScenicAreaPics();
            scenicAreaPics.setScenicAreaId(scenicAreaId);
            scenicAreaPics.setPicUrl(uploadedUrls);
            // 设置描述信息
            if (description != null && !description.trim().isEmpty()) {
                scenicAreaPics.setDescription(description);
            }

            // 保存或更新记录
            boolean result = scenicAreaPicsService.saveOrUpdate(scenicAreaPics);
            if (result) {
                return ApiResult.success("批量上传成功", uploadedUrls);
            } else {
                return ApiResult.error("保存图片记录失败");
            }
        } catch (IOException e) {
            return ApiResult.error("图片上传异常: " + e.getMessage());
        }
    }

    /**
     * 批量删除景区图片
     */
    @DeleteMapping("/batch/delete")
    public Result<Boolean> batchDelete(@RequestBody List<Integer> ids) {
        return ApiResult.success(scenicAreaPicsService.batchDelete(ids));
    }

    /**
     * 批量更新景区图片
     */
    @PutMapping("/batch/update")
    public Result<Boolean> batchUpdate(@RequestBody List<ScenicAreaPics> scenicAreaPicsList) {
        return ApiResult.success(scenicAreaPicsService.batchUpdate(scenicAreaPicsList));
    }

    /**
     * 查询景区图片列表
     */
    @GetMapping("/list")
    public Result<List<ScenicAreaPics>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer scenicAreaId) {
        try {
            List<ScenicAreaPics> result = scenicAreaPicsService.query(scenicAreaId, current, size);
            return ApiResult.success(result);
        } catch (Exception e) {
            return ApiResult.error("查询景区图片列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据景区ID获取所有图片
     */
    @GetMapping("/area/{scenicAreaId}")
    public Result<List<ScenicAreaPics>> getByScenicAreaId(@PathVariable Integer scenicAreaId) {
        try {
            List<ScenicAreaPics> result = scenicAreaPicsService.getByScenicAreaId(scenicAreaId);
            return ApiResult.success(result);
        } catch (Exception e) {
            return ApiResult.error("获取景区图片失败: " + e.getMessage());
        }
    }
} 