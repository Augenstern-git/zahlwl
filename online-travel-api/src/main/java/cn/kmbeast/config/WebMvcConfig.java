package cn.kmbeast.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.PostConstruct;
import java.io.File;

/**
 * Web MVC 配置
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${file.upload.path:./upload}")
    private String uploadPath;
    
    @Value("${server.servlet.context-path:/api/online-travel-sys/v1.0}")
    private String contextPath;
    
    @Value("${file.access.url:http://localhost:8080/files}")
    private String accessUrl;
    
    @PostConstruct
    public void init() {
        // 初始化配置
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 获取文件的真实路径
        String path = new File(uploadPath).getAbsolutePath();
        
        // 确保上传目录存在
        File uploadDir = new File(path);
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            if (!created) {
                // 目录创建失败
                System.err.println("创建上传目录失败: " + path);
            }
        }
        
        // 静态资源映射 - 支持图片和视频访问
        registry.addResourceHandler("/files/**")
                .addResourceLocations("file:" + path + File.separator)
                .setCachePeriod(3600)
                .resourceChain(true);
                
        // 添加Swagger UI资源映射
        registry.addResourceHandler("swagger-ui.html")
                .addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/");
    }
} 