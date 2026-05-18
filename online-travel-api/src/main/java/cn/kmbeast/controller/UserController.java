package cn.kmbeast.controller;

import cn.kmbeast.aop.Pager;
import cn.kmbeast.aop.Protector;
import cn.kmbeast.common.HoneyLogs;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.extend.UserQueryDto;
import cn.kmbeast.pojo.dto.update.UserLoginDTO;
import cn.kmbeast.pojo.dto.update.UserRegisterDTO;
import cn.kmbeast.pojo.dto.update.UserUpdateDTO;
import cn.kmbeast.pojo.dto.update.ResetPasswordDTO;
import cn.kmbeast.pojo.entity.User;
import cn.kmbeast.pojo.vo.ChartVO;
import cn.kmbeast.pojo.vo.UserVO;
import cn.kmbeast.service.UserService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

    /**
     * 用户登录
     *
     * @param userLoginDTO 登录入参
     * @return Result<String> 响应结果
     */
    @PostMapping(value = "/login")
    @ResponseBody
    @HoneyLogs(operation = "用户登录", type = "登录")
    public Result<Object> login(@RequestBody UserLoginDTO userLoginDTO) {
        return userService.login(userLoginDTO);
    }

    /**
     * token校验
     */
    @Protector
    @GetMapping(value = "/auth")
    @ResponseBody
    public Result<UserVO> auth() {
        return userService.auth();
    }

    /**
     * 通过ID查询用户信息
     *
     * @param id 用户ID
     * @return Result<UserVO>
     */
    @Protector
    @GetMapping(value = "/getById/{id}")
    @ResponseBody
    public Result<UserVO> getById(@PathVariable Integer id) {
        return userService.getById(id);
    }

    /**
     * 用户注册
     *
     * @param userRegisterDTO 注册入参
     * @return Result<String> 响应结果
     */
    @PostMapping(value = "/register")
    @ResponseBody
    @HoneyLogs(operation = "用户注册", type = "注册")
    public Result<String> register(@RequestBody UserRegisterDTO userRegisterDTO) {
        return userService.register(userRegisterDTO);
    }

    /**
     * 通过邮箱和验证码重置密码
     *
     * @param resetPasswordDTO 重置密码参数
     * @return Result<String> 响应结果
     */
    @PostMapping(value = "/reset-password")
    @ResponseBody
    @HoneyLogs(operation = "重置密码", type = "修改")
    public Result<String> resetPassword(@RequestBody ResetPasswordDTO resetPasswordDTO) {
        return userService.resetPasswordByEmail(resetPasswordDTO);
    }

    /**
     * 后台新增用户
     *
     * @param userRegisterDTO 注册入参
     * @return Result<String> 响应结果
     */
    @Protector(role = "管理员")
    @PostMapping(value = "/insert")
    @ResponseBody
    @HoneyLogs(operation = "新增用户", type = "新增")
    public Result<String> insert(@RequestBody UserRegisterDTO userRegisterDTO) {
        return userService.insert(userRegisterDTO);
    }

    /**
     * 用户信息修改
     *
     * @param userUpdateDTO 修改信息入参
     * @return Result<String> 响应结果
     */
    @PostMapping(value = "/update")
    @Protector
    @PutMapping(value = "/update")
    @ResponseBody
    @HoneyLogs(operation = "修改用户信息", type = "修改")
    public Result<String> update(@RequestBody UserUpdateDTO userUpdateDTO) {
        return userService.update(userUpdateDTO);
    }

    /**
     * 后台用户信息修改
     *
     * @param user 信息实体
     * @return Result<String> 响应结果
     */
    @Protector(role = "管理员")
    @PutMapping(value = "/backUpdate")
    @ResponseBody
    @HoneyLogs(operation = "后台修改用户信息", type = "修改")
    public Result<String> backUpdate(@RequestBody User user) {
        return userService.backUpdate(user);
    }

    /**
     * 用户修改密码
     *
     * @param map 修改信息入参
     * @return Result<String> 响应结果
     */
    @PostMapping(value = "/updatePwd")
    @Protector
    @PutMapping(value = "/updatePwd")
    @ResponseBody
    @HoneyLogs(operation = "修改密码", type = "修改")
    public Result<String> updatePwd(@RequestBody Map<String, String> map) {
        return userService.updatePwd(map);
    }

    /**
     * 批量删除用户信息
     */
    @Protector(role = "管理员")
    @DeleteMapping(value = "/batchDelete")
    @ResponseBody
    @HoneyLogs(operation = "批量删除用户", type = "批量删除")
    public Result<String> batchDelete(@RequestBody List<Integer> ids) {
        return userService.batchDelete(ids);
    }

    /**
     * 删除用户信息
     */
    @Protector(role = "管理员")
    @DeleteMapping(value = "/delete/{id}")
    @ResponseBody
    @HoneyLogs(operation = "删除用户", type = "删除")
    public Result<String> delete(@PathVariable Integer id) {
        return userService.delete(id);
    }

    /**
     * 查询用户数据
     *
     * @param userQueryDto 查询参数
     * @return Result<List < User>> 响应结果
     */
    @Pager
    @Protector(role = "管理员")
    @PostMapping(value = "/query")
    @ResponseBody
    public Result<List<User>> query(@RequestBody UserQueryDto userQueryDto) {
        return userService.query(userQueryDto);
    }

    /**
     * 统计用户存量数据
     *
     * @return Result<List < ChartVO>> 响应结果
     */
    @Protector(role = "管理员")
    @GetMapping(value = "/daysQuery/{day}")
    @ResponseBody
    public Result<List<ChartVO>> query(@PathVariable Integer day) {
        return userService.daysQuery(day);
    }

}