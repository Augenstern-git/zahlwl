package cn.kmbeast.utils;

import cn.kmbeast.context.LocalThreadHolder;
import cn.kmbeast.mapper.UserMapper;
import cn.kmbeast.pojo.entity.User;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * Token工具类，用于获取当前登录用户信息
 */
public class TokenUtils {

    private static UserMapper userMapper;

    /**
     * 设置UserMapper
     * @param mapper UserMapper实例
     */
    public static void setUserMapper(UserMapper mapper) {
        userMapper = mapper;
    }

    /**
     * 获取当前登录用户信息
     * @return 当前登录用户
     */
    public static User getCurrentUser() {
        // 从ThreadLocal中获取当前用户ID
        Integer userId = LocalThreadHolder.getUserId();
        if (userId == null) {
            return null;
        }
        
        // 根据用户ID查询用户信息
        if (userMapper != null) {
            User queryUser = User.builder().id(userId).build();
            return userMapper.getByActive(queryUser);
        }
        
        return null;
    }

    /**
     * 获取当前请求对象
     * @return HttpServletRequest
     */
    public static HttpServletRequest getRequest() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes != null) {
            return requestAttributes.getRequest();
        }
        return null;
    }
} 