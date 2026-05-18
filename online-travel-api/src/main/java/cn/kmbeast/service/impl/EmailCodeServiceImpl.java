package cn.kmbeast.service.impl;

import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.service.EmailCodeService;
import cn.kmbeast.utils.EmailUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 邮箱验证码服务实现类
 */
@Service
@Slf4j
public class EmailCodeServiceImpl implements EmailCodeService {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    
    @Resource
    private EmailUtil emailUtil;

    // Redis中存储验证码的前缀
    private static final String EMAIL_CODE_PREFIX = "email:code:";
    
    // 验证码有效期（分钟）
    private static final int CODE_EXPIRE_MINUTES = 5;
    
    // 验证码位数
    private static final int CODE_LENGTH = 6;

    /**
     * 发送邮箱验证码
     *
     * @param email 邮箱地址
     * @return 操作结果
     */
    @Override
    public Result<String> sendEmailCode(String email) {
        try {
            // 生成随机6位验证码
            String code = generateCode(CODE_LENGTH);
            
            // 构造邮件内容
            String subject = "芷岸花澜文旅平台 - 验证码";
            String content = "欢迎使用芷岸花澜文旅平台，登录验证码：" + code + "，五分钟内有效，请妥善保管！";
            
            // 发送邮件
            emailUtil.sendSimpleMail(email, subject, content);
            
            // 将验证码保存到Redis，设置过期时间为5分钟
            String key = EMAIL_CODE_PREFIX + email;
            redisTemplate.opsForValue().set(key, code, CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);
            
            return ApiResult.success("验证码已发送到邮箱，请查收");
        } catch (Exception e) {
            log.error("发送邮箱验证码失败: {}", e.getMessage(), e);
            return ApiResult.error("发送验证码失败，请稍后重试");
        }
    }

    /**
     * 验证邮箱验证码
     *
     * @param email 邮箱地址
     * @param code 验证码
     * @return 是否验证通过
     */
    @Override
    public boolean verifyEmailCode(String email, String code) {
        String key = EMAIL_CODE_PREFIX + email;
        Object savedCode = redisTemplate.opsForValue().get(key);
        
        // 验证通过后立即删除验证码
        if (savedCode != null && savedCode.toString().equals(code)) {
            redisTemplate.delete(key);
            return true;
        }
        
        return false;
    }
    
    /**
     * 生成指定长度的随机数字验证码
     *
     * @param length 验证码长度
     * @return 生成的验证码
     */
    private String generateCode(int length) {
        Random random = new Random();
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < length; i++) {
            builder.append(random.nextInt(10));
        }
        return builder.toString();
    }
} 