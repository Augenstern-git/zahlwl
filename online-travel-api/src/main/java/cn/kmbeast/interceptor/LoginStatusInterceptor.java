package cn.kmbeast.interceptor;

import cn.kmbeast.mapper.UserMapper;
import cn.kmbeast.pojo.entity.User;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.context.LocalThreadHolder;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.Writer;

/**
 * 登录状态检查拦截器
 */
@Component
public class LoginStatusInterceptor implements HandlerInterceptor {

    @Resource
    private UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        try {
            // 获取当前用户ID，添加空值检查
            Integer userId = LocalThreadHolder.getUserId();
            if (userId == null) {
                return true; // 让JWT拦截器处理未登录情况
            }

            // 查询用户登录状态
            User user = userMapper.getByActive(User.builder().id(userId).build());
            if (user != null && !user.getIsLogin()) {
                // 用户被禁用登录，清除token并返回错误信息
                response.setContentType("application/json;charset=UTF-8");
                Writer writer = response.getWriter();
                writer.write(JSONObject.toJSONString(ApiResult.error("账号已被禁用登录")));
                writer.flush();
                writer.close();
                return false;
            }
        } catch (NullPointerException e) {
            // 捕获空指针异常，直接放行，让JWT拦截器处理
            return true;
        }

        return true;
    }
} 