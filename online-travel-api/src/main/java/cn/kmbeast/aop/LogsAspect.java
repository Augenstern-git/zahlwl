package cn.kmbeast.aop;

import cn.kmbeast.common.HoneyLogs;
import cn.kmbeast.pojo.Logs;
import cn.kmbeast.pojo.entity.User;
import cn.kmbeast.service.LogsService;
import cn.kmbeast.utils.IpUtils;
import cn.kmbeast.utils.TokenUtils;
import cn.kmbeast.context.LocalThreadHolder;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.concurrent.CompletableFuture;

/**
 * 日志切面
 */
@Component
@Aspect
@Slf4j
public class LogsAspect {

    @Resource
    private LogsService logsService;

    /**
     * 记录操作日志
     * 
     * @param joinPoint 连接点
     * @param honeyLogs 日志注解
     * @param jsonResult 方法返回结果
     */
    @AfterReturning(pointcut = "@annotation(honeyLogs)", returning = "jsonResult")
    public void recordLog(JoinPoint joinPoint, HoneyLogs honeyLogs, Object jsonResult) {
        try {
            // 获取HttpServletRequest对象
            HttpServletRequest request = TokenUtils.getRequest();
            if (request == null) {
                log.warn("记录日志信息失败，未获取到当前请求信息");
                return;
            }
            
            // 获取到请求的ip
            String ip = IpUtils.getIpAddr(request);
            
            // 获取当前时间
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String currentTime = sdf.format(new Date());
            
            // 获取当前登录的用户的信息
            User loginUser = TokenUtils.getCurrentUser();
            String username = "未登录用户";
            
            // 如果用户已登录，获取用户名
            if (loginUser != null) {
                username = loginUser.getUserName();
            } else {
                // 尝试从方法参数中获取用户信息
                Object[] args = joinPoint.getArgs();
                if (args != null && args.length > 0) {
                    for (Object arg : args) {
                        if (arg instanceof User) {
                            loginUser = (User) arg;
                            username = loginUser.getUserName();
                            break;
                        }
                    }
                }
                
                // 尝试从LocalThreadHolder中获取用户ID
                Integer userId = LocalThreadHolder.getUserId();
                if (userId != null) {
                    username = "用户ID:" + userId;
                }
            }
            
            // 构建日志对象
            Logs logs = Logs.builder()
                    .operation(honeyLogs.operation())
                    .type(honeyLogs.type())
                    .ip(ip)
                    .user(username)
                    .time(currentTime)
                    .build();

            // 异步记录日志信息
            CompletableFuture.runAsync(() -> {
                try {
                    logsService.save(logs);
                } catch (Exception e) {
                    log.error("异步保存日志失败", e);
                }
            });
        } catch (Exception e) {
            log.error("记录操作日志失败", e);
        }
    }
} 