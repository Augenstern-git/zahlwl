package cn.kmbeast.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * 文件路径工具类
 */
@Slf4j
@Component
public class FilePathUtil {

    @Value("${file.upload.path:/upload}")
    private String uploadPath;

    @Value("${file.access.url:http://localhost:8080/files}")
    private String accessUrl;

    @Value("${my-server.api-context-path:/api/online-travel-sys/v1.0}")
    private String apiContextPath;

    /**
     * 获取文件上传基础路径
     */
    public String getUploadPath() {
        return uploadPath;
    }

    /**
     * 获取文件访问基础URL
     */
    public String getAccessUrl() {
        return accessUrl;
    }

    /**
     * 获取完整的文件访问URL
     *
     * @param relativePath 相对路径
     * @return 完整的访问URL
     */
    public String getFullAccessUrl(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) {
            return accessUrl;
        }
        
        // 避免重复添加基础URL
        if (relativePath.startsWith(accessUrl)) {
            return relativePath;
        }
        
        // 确保路径以/开头
        if (!relativePath.startsWith("/")) {
            relativePath = "/" + relativePath;
        }
        return accessUrl + relativePath;
    }

    /**
     * 获取文件访问URL（getFullAccessUrl的别名方法）
     *
     * @param relativePath 相对路径
     * @return 完整的访问URL
     */
    public String getFileAccessUrl(String relativePath) {
        return getFullAccessUrl(relativePath);
    }

    /**
     * 检查并处理文件路径
     * 如果是旧的文件路径格式，转换为新的文件路径格式
     * 如果已经是新的路径格式或其他路径，则直接返回
     *
     * @param filePath 文件路径
     * @return 转换后的路径
     */
    public String convertToStandardPath(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return filePath;
        }

        // 如果已经是新路径格式，直接返回
        if (filePath.startsWith(accessUrl)) {
            return filePath;
        }

        // 如果是旧的本地文件路径，转换为新的路径格式
        if (filePath.contains("/file/getFile")) {
            String fileName = filePath.substring(filePath.indexOf("fileName=") + 9);
            // 这里简单处理，实际情况可能需要更复杂的逻辑
            return accessUrl + "/images/" + fileName;
        }

        // 其他情况，直接返回原路径
        return filePath;
    }

    /**
     * 检查是否是本地文件路径
     *
     * @param filePath 文件路径
     * @return 是否是本地文件路径
     */
    public boolean isLocalPath(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }
        return filePath.contains("/file/getFile") || filePath.startsWith(accessUrl);
    }

    /**
     * 获取完整的文件存储路径
     *
     * @param relativePath 相对路径
     * @return 完整的存储路径
     */
    public String getFullStoragePath(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) {
            return uploadPath;
        }
        // 确保路径以/开头
        if (!relativePath.startsWith("/")) {
            relativePath = "/" + relativePath;
        }
        return uploadPath + relativePath;
    }

    /**
     * 创建目录
     *
     * @param path 目录路径
     * @return 是否创建成功
     */
    public boolean createDirectory(String path) {
        File directory = new File(path);
        if (!directory.exists()) {
            boolean created = directory.mkdirs();
            if (!created) {
                return false;
            }
        }
        return true;
    }

    /**
     * 删除文件
     *
     * @param path 文件路径
     * @return 是否删除成功
     */
    public boolean deleteFile(String path) {
        File file = new File(path);
        if (file.exists()) {
            boolean deleted = file.delete();
            if (!deleted) {
                return false;
            }
            return true;
        }
        return true;
    }

    /**
     * 检查文件是否存在
     *
     * @param path 文件路径
     * @return 是否存在
     */
    public boolean exists(String path) {
        return new File(path).exists();
    }
} 