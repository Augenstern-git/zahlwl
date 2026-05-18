package cn.kmbeast.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * 本地文件上传工具类
 */
@Slf4j
@Component
public class LocalFileUtil {

    @Value("${file.upload.path:./upload}")
    private String uploadPath;

    @Value("${file.access.url:http://localhost:8080/files}")
    private String accessUrl;

    @Value("${file.allowed-image-types:image/jpeg,image/png,image/gif,image/webp}")
    private String allowedImageTypes;

    @Value("${file.allowed-video-types:video/mp4,video/avi,video/quicktime,video/x-msvideo}")
    private String allowedVideoTypes;

    @Value("${file.max-image-size:10485760}")
    private long maxImageSize; // 默认10MB

    @Value("${file.max-video-size:52428800}")
    private long maxVideoSize; // 默认50MB

    private String baseDir;
    private Set<String> imageTypesSet;
    private Set<String> videoTypesSet;
    
    private static final DateTimeFormatter YEAR_MONTH_DAY_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM");
    private static final DateTimeFormatter YEAR_MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM");

    @PostConstruct
    public void init() {
        try {
            // 初始化上传路径
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                boolean created = uploadDir.mkdirs();
                if (!created) {
                    throw new IOException("无法创建上传目录: " + uploadPath);
                }
            }
            baseDir = uploadDir.getAbsolutePath();
            
            // 确保路径以斜杠结尾
            if (!baseDir.endsWith(File.separator)) {
                baseDir = baseDir + File.separator;
            }

            // 初始化允许的文件类型集合
            imageTypesSet = new HashSet<>(Arrays.asList(allowedImageTypes.split(",")));
            videoTypesSet = new HashSet<>(Arrays.asList(allowedVideoTypes.split(",")));

            // 创建基础目录结构
            createDirectory(baseDir + "images");
            createDirectory(baseDir + "videos");
        } catch (Exception e) {
            log.error("初始化文件上传目录失败", e);
            throw new RuntimeException("初始化文件上传目录失败: " + e.getMessage());
        }
    }

    /**
     * 通用文件上传方法
     *
     * @param file 文件
     * @param type 文件类型目录
     * @return 文件访问URL
     */
    public String uploadFile(MultipartFile file, String type) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("上传文件不能为空");
        }

        try {
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                throw new IOException("文件名不能为空");
            }
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + extension;

            // 生成年月目录
            String datePath = LocalDate.now().format(YEAR_MONTH_DAY_FORMATTER);
            
            // 如果是ticket_cover类型，使用images目录
            String actualType = "ticket_cover".equals(type) ? "images" : type;
            
            // 创建目标目录
            String dirPath = actualType + File.separator + datePath;
            String targetDir = baseDir + dirPath;
            createDirectory(targetDir);

            // 保存文件
            File targetFile = new File(targetDir, fileName);
            file.transferTo(targetFile);
            
            // 构造相对路径
            String relativePath = "/" + actualType + "/" + datePath + "/" + fileName;

            // 返回访问URL (相对URL)
            String fileUrl = accessUrl + relativePath.replace("\\", "/");
            return fileUrl;
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new IOException("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传图片
     *
     * @param file 图片文件
     * @return 图片访问URL
     */
    public String uploadImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("上传文件不能为空");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IOException("只能上传图片文件");
        }
        
        // 进一步验证允许的图片类型
        if (!imageTypesSet.contains(contentType)) {
            throw new IOException("不支持的图片类型: " + contentType + "，支持的类型: " + allowedImageTypes);
        }

        // 验证文件大小
        if (file.getSize() > maxImageSize) {
            throw new IOException("图片大小不能超过" + (maxImageSize / (1024 * 1024)) + "MB");
        }

        return uploadFile(file, "images");
    }

    /**
     * 上传视频
     *
     * @param file 视频文件
     * @return 视频访问URL
     */
    public String uploadVideo(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("上传文件不能为空");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("video/")) {
            throw new IOException("只能上传视频文件");
        }
        
        // 进一步验证允许的视频类型
        if (!videoTypesSet.contains(contentType)) {
            throw new IOException("不支持的视频类型: " + contentType + "，支持的类型: " + allowedVideoTypes);
        }

        // 验证文件大小
        if (file.getSize() > maxVideoSize) {
            throw new IOException("视频大小不能超过" + (maxVideoSize / (1024 * 1024)) + "MB");
        }

        return uploadFile(file, "videos");
    }

    /**
     * 创建目录
     *
     * @param path 目录路径
     */
    private void createDirectory(String path) {
        try {
            File directory = new File(path);
            if (!directory.exists()) {
                boolean created = directory.mkdirs();
                if (!created) {
                    throw new IOException("创建目录失败: " + path);
                }
            }
        } catch (Exception e) {
            log.error("创建目录失败: {}", path, e);
            throw new RuntimeException("创建目录失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除文件
     *
     * @param fileUrl 文件URL
     * @return 是否删除成功
     */
    public boolean deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return false;
        }
        
        try {
            // 从URL中提取相对路径
            if (fileUrl.startsWith(accessUrl)) {
                String relativePath = fileUrl.substring(accessUrl.length());
                String absolutePath = baseDir + relativePath.replace("/", File.separator);
                File file = new File(absolutePath);
                if (file.exists()) {
                    return file.delete();
                }
            }
            return false;
        } catch (Exception e) {
            log.error("删除文件失败: {}", fileUrl, e);
            return false;
        }
    }
    
    /**
     * 获取文件扩展名
     *
     * @param filename 文件名
     * @return 扩展名（包含.）
     */
    private String getFileExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        return (dotIndex == -1) ? "" : filename.substring(dotIndex);
    }
} 