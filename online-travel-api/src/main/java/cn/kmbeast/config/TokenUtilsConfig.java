package cn.kmbeast.config;

import cn.kmbeast.mapper.UserMapper;
import cn.kmbeast.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

/**
 * TokenUtils配置类，用于初始化TokenUtils
 */
@Configuration
public class TokenUtilsConfig {

    @Autowired
    private UserMapper userMapper;

    @PostConstruct
    public void init() {
        TokenUtils.setUserMapper(userMapper);
    }
} 