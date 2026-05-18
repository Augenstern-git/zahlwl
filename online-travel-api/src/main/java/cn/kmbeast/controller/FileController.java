package cn.kmbeast.controller;

import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.utils.LocalFileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文件前端控制器
 *
 * @since 2024-03-22
 */
@Slf4j
@RestController
@RequestMapping("/file")
public class FileController {

    @Resource
    private LocalFileUtil localFileUtil;

    /**
     * 获取基础URL
     */
    private String getBaseUrl(HttpServletRequest request) {
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int port = request.getServerPort();
        String contextPath = request.getContextPath();
        
        return scheme + "://" + serverName + (port == 80 || port == 443 ? "" : ":" + port) + contextPath;
    }
    
    /**
     * 通用文件上传（主要用于图片上传）
     *
     * @param file 文件流
     * @return 响应
     */
    @PostMapping("/upload")
    public Result<String> uploadFile(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        try {
            if (file == null || file.isEmpty()) {
                return Result.<String>error("上传文件不能为空");
            }
            
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.<String>error("只能上传图片文件");
            }

            // 验证文件大小
            if (file.getSize() > 10 * 1024 * 1024) {
                return Result.<String>error("图片大小不能超过10MB");
            }
            
            String fileUrl = localFileUtil.uploadImage(file);
            
            return Result.<String>success(fileUrl, "上传成功");
        } catch (IOException e) {
            log.error("图片上传失败", e);
            return Result.<String>error("图片上传异常: " + e.getMessage());
        }
    }
    
    /**
     * 视频上传
     *
     * @param multipartFile 文件流
     * @return 响应
     */
    @PostMapping("/upload/video")
    public Result<String> videoUpload(@RequestParam("file") MultipartFile multipartFile, HttpServletRequest request) {
        try {
            if (multipartFile == null || multipartFile.isEmpty()) {
                return Result.<String>error("上传文件不能为空");
            }
            
            String fileUrl = localFileUtil.uploadVideo(multipartFile);
            
            return Result.<String>success(fileUrl, "上传成功");
        } catch (IOException e) {
            log.error("视频上传失败", e);
            return Result.<String>error("视频上传异常: " + e.getMessage());
        }
    }

    /**
     * 富文本编辑器图片上传
     */
    @PostMapping("/editor/image")
    public Map<String, Object> uploadEditorImage(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (file == null || file.isEmpty()) {
                result.put("errno", 1);
                result.put("message", "上传文件不能为空");
                return result;
            }

            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                result.put("errno", 1);
                result.put("message", "只能上传图片文件");
                return result;
            }

            // 验证文件大小
            if (file.getSize() > 10 * 1024 * 1024) {
                result.put("errno", 1);
                result.put("message", "图片大小不能超过10MB");
                return result;
            }

            // 上传到本地
            String fileUrl = localFileUtil.uploadImage(file);
            
            // 返回富文本编辑器需要的格式
            result.put("errno", 0);
            List<Map<String, String>> data = new ArrayList<>();
            Map<String, String> urlMap = new HashMap<>();
            urlMap.put("url", fileUrl);
            data.add(urlMap);
            result.put("data", data);
            
        } catch (Exception e) {
            log.error("富文本编辑器图片上传失败", e);
            result.put("errno", 1);
            result.put("message", "上传失败：" + e.getMessage());
        }
        return result;
    }

    /**
     * 富文本编辑器视频上传
     */
    @PostMapping("/editor/video")
    public Map<String, Object> uploadEditorVideo(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (file == null || file.isEmpty()) {
                result.put("errno", 1);
                result.put("message", "上传文件不能为空");
                return result;
            }

            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("video/")) {
                result.put("errno", 1);
                result.put("message", "只能上传视频文件");
                return result;
            }

            // 验证文件大小
            if (file.getSize() > 50 * 1024 * 1024) {
                result.put("errno", 1);
                result.put("message", "视频大小不能超过50MB");
                return result;
            }

            // 上传到本地
            String fileUrl = localFileUtil.uploadVideo(file);
            
            // 返回富文本编辑器需要的格式
            result.put("errno", 0);
            List<Map<String, String>> data = new ArrayList<>();
            Map<String, String> urlMap = new HashMap<>();
            urlMap.put("url", fileUrl);
            data.add(urlMap);
            result.put("data", data);
            
        } catch (Exception e) {
            log.error("富文本编辑器视频上传失败", e);
            result.put("errno", 1);
            result.put("message", "上传失败：" + e.getMessage());
        }
        return result;
    }
} 