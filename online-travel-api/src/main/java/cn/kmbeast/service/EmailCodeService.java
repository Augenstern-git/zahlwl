package cn.kmbeast.service;

import cn.kmbeast.pojo.api.Result;

/**
 * 邮箱验证码服务接口
 */
public interface EmailCodeService {
    
    /**
     * 发送邮箱验证码
     *
     * @param email 邮箱地址
     * @return 操作结果
     */
    Result<String> sendEmailCode(String email);
    
    /**
     * 验证邮箱验证码
     *
     * @param email 邮箱地址
     * @param code 验证码
     * @return 是否验证通过
     */
    boolean verifyEmailCode(String email, String code);
} 