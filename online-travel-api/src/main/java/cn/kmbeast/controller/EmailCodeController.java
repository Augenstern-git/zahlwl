package cn.kmbeast.controller;

import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.service.EmailCodeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 邮箱验证码控制器
 */
@RestController
@RequestMapping("/email")
public class EmailCodeController {

    @Resource
    private EmailCodeService emailCodeService;

    /**
     * 发送邮箱验证码
     *
     * @param params 包含email的参数
     * @return 操作结果
     */
    @PostMapping("/code")
    @ResponseBody
    public Result<String> sendEmailCode(@RequestBody Map<String, String> params) {
        String email = params.get("email");
        return emailCodeService.sendEmailCode(email);
    }
} 