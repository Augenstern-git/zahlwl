package cn.kmbeast.pojo.dto.update;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 重置密码DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResetPasswordDTO {
    /**
     * 用户邮箱
     */
    private String userEmail;
    
    /**
     * 验证码
     */
    private String code;
    
    /**
     * 新密码
     */
    private String userPwd;
} 