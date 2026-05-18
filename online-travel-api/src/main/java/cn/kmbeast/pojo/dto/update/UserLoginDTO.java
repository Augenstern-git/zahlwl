package cn.kmbeast.pojo.dto.update;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserLoginDTO {
    /**
     * 账号
     */
    private String userAccount;
    /**
     * 密码
     */
    private String userPwd;
    /**
     * 邮箱地址
     */
    private String userEmail;
    /**
     * 验证码
     */
    private String code;
    /**
     * 登录类型（password：密码登录，email：邮箱验证码登录）
     */
    private String loginType;
}
