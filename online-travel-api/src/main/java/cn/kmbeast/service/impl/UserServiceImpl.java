package cn.kmbeast.service.impl;

import cn.kmbeast.context.LocalThreadHolder;
import cn.kmbeast.mapper.UserMapper;
import cn.kmbeast.pojo.api.ApiResult;
import cn.kmbeast.pojo.api.PageResult;
import cn.kmbeast.pojo.api.Result;
import cn.kmbeast.pojo.dto.query.base.QueryDto;
import cn.kmbeast.pojo.dto.query.extend.UserQueryDto;
import cn.kmbeast.pojo.dto.update.UserLoginDTO;
import cn.kmbeast.pojo.dto.update.UserRegisterDTO;
import cn.kmbeast.pojo.dto.update.UserUpdateDTO;
import cn.kmbeast.pojo.dto.update.ResetPasswordDTO;
import cn.kmbeast.pojo.em.LoginStatusEnum;
import cn.kmbeast.pojo.em.RoleEnum;
import cn.kmbeast.pojo.em.WordStatusEnum;
import cn.kmbeast.pojo.entity.User;
import cn.kmbeast.pojo.vo.ChartVO;
import cn.kmbeast.pojo.vo.UserVO;
import cn.kmbeast.service.EmailCodeService;
import cn.kmbeast.service.UserService;
import cn.kmbeast.utils.CryptoUtil;
import cn.kmbeast.utils.DateUtil;
import cn.kmbeast.utils.JwtUtil;
import cn.kmbeast.utils.FilePathUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import org.apache.commons.codec.binary.Base64;

/**
 * 用户服务实现类
 */
@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private CryptoUtil cryptoUtil;

    @Resource
    private FilePathUtil filePathUtil;
    
    @Resource
    private EmailCodeService emailCodeService;

    /**
     * 用户注册
     *
     * @param userRegisterDTO 注册入参
     * @return Result<String> 响应结果
     */
    @Override
    public Result<String> register(UserRegisterDTO userRegisterDTO) {
        try {
            // 验证账号是否已存在
            User existingUser;
            
            // 邮箱验证
            if (userRegisterDTO.getUserEmail() != null && !userRegisterDTO.getUserEmail().isEmpty()) {
                // 验证邮箱验证码
                if (userRegisterDTO.getCode() == null || userRegisterDTO.getCode().isEmpty()) {
                    return ApiResult.error("请输入验证码");
                }
                
                boolean codeValid = emailCodeService.verifyEmailCode(userRegisterDTO.getUserEmail(), userRegisterDTO.getCode());
                if (!codeValid) {
                    return ApiResult.error("验证码错误或已过期");
                }
                
                // 检查邮箱是否已被注册
                existingUser = userMapper.getByEmail(userRegisterDTO.getUserEmail());
                if (existingUser != null) {
                    return ApiResult.error("该邮箱已被注册，请使用其他邮箱");
                }
            }
            
            // 检查账号是否已存在
            if (userRegisterDTO.getUserAccount() != null && !userRegisterDTO.getUserAccount().isEmpty()) {
                // 直接使用字符串账号进行查询
                existingUser = userMapper.getByAccount(userRegisterDTO.getUserAccount());
                if (existingUser != null) {
                    return ApiResult.error("账号已被注册，请使用其他账号");
                }
            } else {
                return ApiResult.error("请提供有效的账号");
            }

            // 验证角色是否有效
            if (userRegisterDTO.getUserRole() == null) {
                return ApiResult.error("角色类型不能为空");
            }
            
            RoleEnum roleEnum = RoleEnum.getByRole(userRegisterDTO.getUserRole());
            if (roleEnum == null) {
                return ApiResult.error("无效的角色类型，可选值：1(普通用户)、2(商家)");
            }

            // 处理头像路径，确保路径正确
            if (userRegisterDTO.getUserAvatar() != null && !userRegisterDTO.getUserAvatar().isEmpty()) {
                userRegisterDTO.setUserAvatar(filePathUtil.getFileAccessUrl(userRegisterDTO.getUserAvatar()));
            }
            
            // 如果用户名为空，则使用账号作为默认用户名
            if (userRegisterDTO.getUserName() == null || userRegisterDTO.getUserName().trim().isEmpty()) {
                userRegisterDTO.setUserName(userRegisterDTO.getUserAccount());
            }

            // 创建用户实体
            User saveEntity = User.builder()
                .userRole(userRegisterDTO.getUserRole())
                .userName(userRegisterDTO.getUserName())
                .userAccount(userRegisterDTO.getUserAccount())
                .userAvatar(userRegisterDTO.getUserAvatar())
                .userPwd(cryptoUtil.encryptPassword(userRegisterDTO.getUserPwd())) // 使用加密方法
                .userEmail(userRegisterDTO.getUserEmail())
                .createTime(LocalDateTime.now())
                .isLogin(true)           // 默认启用登录状态
                .isWord(false)           // 默认不禁言状态
                .build();

            int result = userMapper.insert(saveEntity);
            if (result > 0) {
                return ApiResult.success("注册成功");
            } else {
                return ApiResult.error("注册失败，请稍后重试");
            }
        } catch (Exception e) {
            log.error("用户注册失败", e);
            return ApiResult.error("注册失败：" + e.getMessage());
        }
    }

    /**
     * 用户登录
     *
     * @param userLoginDTO 登录入参
     * @return Result<String> 响应结果
     */
    @Override
    public Result<Object> login(UserLoginDTO userLoginDTO) {
        try {
            User user = null;
            
            // 根据登录类型判断验证方式
            if ("email".equals(userLoginDTO.getLoginType())) {
                // 邮箱验证码登录
                if (userLoginDTO.getUserEmail() == null || userLoginDTO.getUserEmail().isEmpty()) {
                    return ApiResult.error("请输入邮箱地址");
                }
                
                if (userLoginDTO.getCode() == null || userLoginDTO.getCode().isEmpty()) {
                    return ApiResult.error("请输入验证码");
                }
                
                // 验证邮箱验证码
                boolean codeValid = emailCodeService.verifyEmailCode(userLoginDTO.getUserEmail(), userLoginDTO.getCode());
                if (!codeValid) {
                    return ApiResult.error("验证码错误或已过期");
                }
                
                // 根据邮箱查询用户信息
                user = userMapper.getByEmail(userLoginDTO.getUserEmail());
                if (user == null) {
                    return ApiResult.error("邮箱未注册，请先注册");
                }
            } else {
                // 默认账号密码登录
                if (userLoginDTO.getUserAccount() == null || userLoginDTO.getUserAccount().isEmpty()) {
                    return ApiResult.error("请输入账号");
                }
                
                // 验证账号是否存在
                user = userMapper.getByAccount(userLoginDTO.getUserAccount());
                
                if (user == null) {
                    return ApiResult.error("账号不存在");
                }
                
                // 验证密码
                if (userLoginDTO.getUserPwd() == null || !cryptoUtil.verifyPassword(userLoginDTO.getUserPwd(), user.getUserPwd())) {
                    return ApiResult.error("密码错误");
                }
            }
            
            // 检查用户登录状态
            if (!user.getIsLogin()) {
                return ApiResult.error("账号已被禁用，请联系管理员");
            }

            // 生成token，包含用户ID和角色信息
            String token = JwtUtil.toToken(user.getId(), user.getUserRole());
            Map<String, Object> map = new HashMap<>();
            map.put("token", token);
            map.put("role", user.getUserRole());
            map.put("roleName", RoleEnum.getByRole(user.getUserRole()).getName());
            
            return ApiResult.success("登录成功", map);
        } catch (Exception e) {
            log.error("用户登录失败", e);
            return ApiResult.error("登录失败：" + e.getMessage());
        }
    }

    /**
     * 令牌检验 -- 认证成功返回用户信息
     *
     * @return Result<UserVO>
     */
    @Override
    public Result<UserVO> auth() {
        Integer userId = LocalThreadHolder.getUserId();
        User queryEntity = User.builder().id(userId).build();
        User user = userMapper.getByActive(queryEntity);
        
        // 检查用户是否存在
        if (user == null) {
            return ApiResult.error("用户不存在");
        }
        
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return ApiResult.success(userVO);
    }

    /**
     * 分页查询用户数据
     *
     * @param userQueryDto 分页参数
     * @return Result<List < User>> 响应结果
     */
    @Override
    public Result<List<User>> query(UserQueryDto userQueryDto) {
        List<User> users = userMapper.query(userQueryDto);
        Integer count = userMapper.queryCount(userQueryDto);
        return PageResult.success(users, count);
    }

    /**
     * 用户信息修改
     *
     * @param userUpdateDTO 修改信息入参
     * @return Result<String> 响应结果
     */
    @Override
    public Result<String> update(UserUpdateDTO userUpdateDTO) {
        // 1. 参数校验
        if (userUpdateDTO == null || userUpdateDTO.getId() == null) {
            return ApiResult.error("参数错误");
        }

        // 2. 验证用户是否存在
        User existingUser = userMapper.getByActive(User.builder().id(userUpdateDTO.getId()).build());
        if (existingUser == null) {
            return ApiResult.error("用户不存在");
        }

        // 3. 验证权限
        Integer currentUserId = LocalThreadHolder.getUserId();
        Integer currentUserRole = LocalThreadHolder.getRoleId();
        if (currentUserRole != RoleEnum.ADMIN.getRole() && !currentUserId.equals(userUpdateDTO.getId())) {
            return ApiResult.error("无权限修改其他用户信息");
        }

        // 4. 处理头像路径，确保路径正确
        if (userUpdateDTO.getUserAvatar() != null && !userUpdateDTO.getUserAvatar().isEmpty()) {
            userUpdateDTO.setUserAvatar(filePathUtil.getFileAccessUrl(userUpdateDTO.getUserAvatar()));
        }

        // 5. 创建用户对象
        User user = new User();
        BeanUtils.copyProperties(userUpdateDTO, user);

        // 6. 更新用户
        return userMapper.update(user) > 0 ? ApiResult.success("修改成功") : ApiResult.error("修改失败");
    }

    /**
     * 批量删除用户信息
     */
    @Override
    public Result<String> batchDelete(List<Integer> ids) {
        // 获取当前登录用户ID
        Integer currentUserId = LocalThreadHolder.getUserId();
        if (ids != null && ids.contains(currentUserId)) {
            return ApiResult.error("不能删除当前登录用户");
        }
        userMapper.batchDelete(ids);
        return ApiResult.success();
    }

    /**
     * 用户信息修改密码
     *
     * @param map 修改信息入参
     * @return Result<String> 响应结果
     */
    @Override
    public Result<String> updatePwd(Map<String, String> map) {
        // 1. 参数校验
        if (map == null || map.get("newPwd") == null || map.get("newPwd").isEmpty()) {
            return ApiResult.error("参数错误");
        }

        // 2. 获取当前登录用户
        Integer currentUserId = LocalThreadHolder.getUserId();
        User user = userMapper.getByActive(User.builder().id(currentUserId).build());
        if (user == null) {
            return ApiResult.error("用户不存在");
        }

        // 3. 设置新密码
        user.setUserPwd(cryptoUtil.encryptPassword(map.get("newPwd")));
        user.setUpdateTime(LocalDateTime.now());

        // 4. 更新密码
        return userMapper.update(user) > 0 ? ApiResult.success("密码修改成功") : ApiResult.error("密码修改失败");
    }

    /**
     * 通过ID查询用户信息
     *
     * @param id 用户ID
     */
    @Override
    public Result<UserVO> getById(Integer id) {
        // 获取当前用户ID和角色
        Integer currentUserId = LocalThreadHolder.getUserId();
        Integer currentUserRole = LocalThreadHolder.getRoleId();
        
        // 参数检查
        if (id == null) {
            return ApiResult.error("参数错误");
        }
        
        // 获取要查询的用户信息
        User user = userMapper.getByActive(User.builder().id(id).build());
        if (user == null) {
            return ApiResult.error("用户不存在");
        }

        // 验证权限
        // 1. 管理员可以查看任何用户信息
        // 2. 普通用户和商家只能查看自己的信息
        if (currentUserRole != RoleEnum.ADMIN.getRole() && !currentUserId.equals(user.getId())) {
            return ApiResult.error("无权限查看其他用户信息");
        }

        // 转换为VO对象
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        
        return ApiResult.success(userVO);
    }

    /**
     * 后台新增用户
     *
     * @param userRegisterDTO 注册入参
     * @return Result<String> 响应结果
     */
    @Override
    public Result<String> insert(UserRegisterDTO userRegisterDTO) {
        try {
            // 验证账号是否已存在
            User entity = userMapper.getByAccount(userRegisterDTO.getUserAccount());
            if (Objects.nonNull(entity)) {
                return ApiResult.error("账号已被注册，请使用其他账号");
            }

            // 验证角色是否有效
            if (userRegisterDTO.getUserRole() == null) {
                return ApiResult.error("角色类型不能为空");
            }
            
            RoleEnum roleEnum = RoleEnum.getByRole(userRegisterDTO.getUserRole());
            if (roleEnum == null) {
                return ApiResult.error("无效的角色类型，可选值：1(普通用户)、2(商家)");
            }

            // 处理头像路径，确保路径正确
            if (userRegisterDTO.getUserAvatar() != null && !userRegisterDTO.getUserAvatar().isEmpty()) {
                userRegisterDTO.setUserAvatar(filePathUtil.getFileAccessUrl(userRegisterDTO.getUserAvatar()));
            }
            
            // 如果用户名为空，则使用账号作为默认用户名
            if (userRegisterDTO.getUserName() == null || userRegisterDTO.getUserName().trim().isEmpty()) {
                userRegisterDTO.setUserName(userRegisterDTO.getUserAccount());
            }

            // 创建用户实体
            User saveEntity = User.builder()
                    .userRole(userRegisterDTO.getUserRole())
                    .userName(userRegisterDTO.getUserName())
                    .userAccount(userRegisterDTO.getUserAccount())
                    .userAvatar(userRegisterDTO.getUserAvatar())
                    .userPwd(cryptoUtil.encryptPassword(userRegisterDTO.getUserPwd())) // 使用加密方法
                    .userEmail(userRegisterDTO.getUserEmail())
                    .createTime(LocalDateTime.now())
                    .isLogin(true)           // 默认启用登录状态
                    .isWord(false)           // 默认不禁言状态
                    .build();

            int result = userMapper.insert(saveEntity);
            if (result > 0) {
                return ApiResult.success("注册成功");
            } else {
                return ApiResult.error("注册失败，请稍后重试");
            }
        } catch (Exception e) {
            log.error("用户注册失败", e);
            return ApiResult.error("注册失败：" + e.getMessage());
        }
    }

    /**
     * 后台用户信息修改
     *
     * @param user 信息实体
     * @return Result<String> 响应结果
     */
    @Override
    public Result<String> backUpdate(User user) {
        // 1. 参数校验
        if (user == null || user.getId() == null) {
            return ApiResult.error("参数错误");
        }

        // 2. 验证用户是否存在
        User existingUser = userMapper.getByActive(User.builder().id(user.getId()).build());
        if (existingUser == null) {
            return ApiResult.error("用户不存在");
        }

        // 3. 如果修改了登录状态，需要特殊处理
        if (user.getIsLogin() != null && !user.getIsLogin()) {
            // 设置更新时间为当前时间
            user.setUpdateTime(LocalDateTime.now());
            // 更新用户信息
            int result = userMapper.update(user);
            if (result > 0) {
                return ApiResult.success("用户已被禁用登录");
            }
            return ApiResult.error("修改失败");
        }

        // 4. 如果修改了密码，需要加密
        if (user.getUserPwd() != null && !user.getUserPwd().isEmpty()) {
            // 使用与前端一致的加密方式（MD5 + AES）
            user.setUserPwd(cryptoUtil.encryptPassword(user.getUserPwd()));
        }

        // 5. 处理头像路径，确保路径正确
        if (user.getUserAvatar() != null && !user.getUserAvatar().isEmpty()) {
            user.setUserAvatar(filePathUtil.getFileAccessUrl(user.getUserAvatar()));
        }

        // 6. 普通更新
        user.setUpdateTime(LocalDateTime.now());
        return userMapper.update(user) > 0 ? ApiResult.success("修改成功") : ApiResult.error("修改失败");
    }

    /**
     * 统计指定时间里面的用户存量数据
     *
     * @param day 天数
     * @return Result<List < ChartVO>>
     */
    @Override
    public Result<List<ChartVO>> daysQuery(Integer day) {
        QueryDto queryDto = DateUtil.startAndEndTime(day);
        UserQueryDto userQueryDto = new UserQueryDto();
        userQueryDto.setStartTime(queryDto.getStartTime());
        userQueryDto.setEndTime(queryDto.getEndTime());
        List<User> userList = userMapper.query(userQueryDto);
        List<LocalDateTime> localDateTimes = userList.stream().map(User::getCreateTime).collect(Collectors.toList());
        List<ChartVO> chartVOS = DateUtil.countDatesWithinRange(day, localDateTimes);
        return ApiResult.success(chartVOS);
    }

    /**
     * 删除用户信息
     *
     * @param id 用户ID
     * @return Result<String> 响应结果
     */
    @Override
    public Result<String> delete(Integer id) {
        // 获取当前登录用户ID
        Integer currentUserId = LocalThreadHolder.getUserId();
        
        // 检查是否尝试删除当前登录用户
        if (currentUserId.equals(id)) {
            return ApiResult.error("不能删除当前登录用户");
        }
        
        // 验证用户是否存在
        User user = userMapper.getByActive(User.builder().id(id).build());
        if (!Objects.nonNull(user)) {
            return ApiResult.error("用户不存在");
        }

        // 删除用户
        int delete = userMapper.delete(id);
        if (delete > 0) {
            return ApiResult.success("删除成功");
        }
        return ApiResult.error("删除失败");
    }

    /**
     * 通过邮箱验证码重置密码
     *
     * @param resetPasswordDTO 重置密码参数
     * @return 操作结果
     */
    @Override
    public Result<String> resetPasswordByEmail(ResetPasswordDTO resetPasswordDTO) {
        try {
            // 参数校验
            if (resetPasswordDTO == null) {
                return ApiResult.error("参数错误");
            }
            
            // 验证邮箱是否存在
            if (resetPasswordDTO.getUserEmail() == null || resetPasswordDTO.getUserEmail().isEmpty()) {
                return ApiResult.error("邮箱不能为空");
            }
            
            // 验证验证码是否存在
            if (resetPasswordDTO.getCode() == null || resetPasswordDTO.getCode().isEmpty()) {
                return ApiResult.error("验证码不能为空");
            }
            
            // 验证新密码是否有效
            if (resetPasswordDTO.getUserPwd() == null || resetPasswordDTO.getUserPwd().isEmpty()) {
                return ApiResult.error("新密码不能为空");
            }
            
            // 密码长度和格式验证
            String pwd = resetPasswordDTO.getUserPwd();
            if (pwd.length() < 6) {
                return ApiResult.error("密码长度不能小于6位");
            }
            
            // 字母和数字组合的密码格式验证
            boolean hasLetter = false;
            boolean hasDigit = false;
            for (char c : pwd.toCharArray()) {
                if (Character.isLetter(c)) {
                    hasLetter = true;
                } else if (Character.isDigit(c)) {
                    hasDigit = true;
                }
                if (hasLetter && hasDigit) {
                    break;
                }
            }
            if (!hasLetter || !hasDigit) {
                return ApiResult.error("密码必须包含字母和数字");
            }
            
            // 验证邮箱验证码
            boolean codeValid = emailCodeService.verifyEmailCode(resetPasswordDTO.getUserEmail(), resetPasswordDTO.getCode());
            if (!codeValid) {
                return ApiResult.error("验证码错误或已过期");
            }
            
            // 查询用户
            User user = userMapper.getByEmail(resetPasswordDTO.getUserEmail());
            if (user == null) {
                return ApiResult.error("邮箱未注册");
            }
            
            // 更新密码
            User updateUser = User.builder()
                    .id(user.getId())
                    .userPwd(cryptoUtil.encryptPassword(resetPasswordDTO.getUserPwd()))
                    .updateTime(LocalDateTime.now())
                    .build();
                    
            int result = userMapper.update(updateUser);
            if (result > 0) {
                return ApiResult.success("密码重置成功");
            } else {
                return ApiResult.error("密码重置失败，请稍后重试");
            }
        } catch (Exception e) {
            log.error("密码重置失败", e);
            return ApiResult.error("密码重置失败：" + e.getMessage());
        }
    }
}
