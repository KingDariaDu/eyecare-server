package com.dby.eyecareserver.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.hutool.crypto.SecureUtil;
import com.dby.eyecareserver.config.JwtUtil;
import com.dby.eyecareserver.dto.ResultDto;
import com.dby.eyecareserver.entity.User;
import com.dby.eyecareserver.service.UserService;
import com.dby.eyecareserver.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户管理控制器
 * <p>提供注册、登录、更新、重置密码、删除、查询接口。
 * 密码使用 BCrypt 加密存储；登录成功返回服务端 token。</p>
 */
@Tag(name = "用户管理")
@CrossOrigin
@RestController
public class UserController {

    @Autowired
    private UserService userService;

    /** BCrypt 密码加密器（每次 encode 自动生成随机盐，不可逆） */
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * 注册用户
     * @param username 用户名（唯一）
     * @param password 密码
     * @param phone    手机号
     */
    @Operation(summary = "注册用户", description = "用户名密码注册")
    @Parameters({
            @Parameter(name = "username", description = "用户名", required = true),
            @Parameter(name = "password", description = "密码", required = true),
            @Parameter(name = "phone", description = "电话", required = true)
    })
    @PostMapping("/user/register")
    public ResultDto register(String username, String password, String phone) {
        // 1. 用户名唯一校验
        User user = userService.getOne(new QueryWrapper<User>().eq("username", username));
        if (user != null) {
            return ResultDto.error().setMsg("用户已存在");
        }
        // 2. 创建用户：密码 BCrypt 加密
        user = new User();
        user.setUsername(username);
        user.setPhone(phone);
        user.setPassword(encoder.encode(password));
        user.setRegisterTime(new Date());
        boolean b = userService.save(user);
        // 3. 返回安全视图（不含 password/token）
        return b ? ResultDto.ok().setMsg("注册成功").setData(UserVO.from(user))
                 : ResultDto.error().setMsg("注册失败");
    }

    /**
     * 登录验证
     * @param username 用户名
     * @param password 密码
     */
    @Operation(summary = "登录验证")
    @Parameters({
        @Parameter(name = "username", description = "用户名", required = true),
        @Parameter(name = "password", description = "密码", required = true)
    })
    @PostMapping("/user/login")
    public ResultDto login(String username, String password) {
        User user = userService.getOne(new QueryWrapper<User>().eq("username", username));
        if (user == null) {
            return ResultDto.error().setMsg("用户不存在");
        }
        // 1. BCrypt 校验密码（新用户）
        if (encoder.matches(password, user.getPassword())) {
            return loginSuccess(user);
        }
        // 2. 兼容旧数据：旧密码为 MD5(password + 盐token)，校验成功后升级为 BCrypt
        if (user.getToken() != null && !user.getToken().isEmpty()) {
            String legacy = SecureUtil.md5(password + user.getToken());
            if (legacy.equals(user.getPassword())) {
                // 升级旧密码为 BCrypt，清除旧盐
                user.setPassword(encoder.encode(password));
                user.setToken(null);
                userService.updateById(user);
                return loginSuccess(user);
            }
        }
        return ResultDto.error().setMsg("密码错误");
    }

    /**
     * 更新用户信息
     */
    @Operation(summary = "更新用户信息")
    @Parameters({
        @Parameter(name = "id", description = "用户ID", required = true),
        @Parameter(name = "name", description = "真实姓名"),
        @Parameter(name = "gender", description = "性别"),
        @Parameter(name = "age", description = "年龄"),
        @Parameter(name = "email", description = "邮箱")
    })
    @PostMapping("/user/update")
    public ResultDto updateUserInfo(Integer id, String name, String gender, Integer age, String email) {
        User user = userService.getById(id);
        if (user == null) {
            return ResultDto.error().setMsg("用户不存在");
        }
        user.setName(name);
        user.setGender(gender);
        user.setAge(age);
        user.setEmail(email);
        boolean success = userService.updateById(user);
        return success ? ResultDto.ok().setMsg("更新成功") : ResultDto.error().setMsg("更新失败");
    }

    /**
     * 重置密码（凭手机号验证身份）
     */
    @Operation(summary = "重置密码")
    @Parameters({
        @Parameter(name = "username", description = "用户名", required = true),
        @Parameter(name = "newPassword", description = "新密码", required = true),
        @Parameter(name = "phone", description = "验证手机号", required = true)
    })
    @PostMapping("/user/reset-password")
    public ResultDto resetPassword(String username, String newPassword, String phone) {
        User user = userService.getOne(new QueryWrapper<User>()
            .eq("username", username)
            .eq("phone", phone));
        if (user == null) {
            return ResultDto.error().setMsg("用户信息不匹配");
        }
        // BCrypt 重置密码
        user.setPassword(encoder.encode(newPassword));
        boolean success = userService.updateById(user);
        return success ? ResultDto.ok().setMsg("密码重置成功") : ResultDto.error().setMsg("密码重置失败");
    }

    /**
     * 删除用户
     */
    @Operation(summary = "删除用户")
    @Parameter(name = "id", description = "用户ID", required = true)
    @DeleteMapping("/user/delete")
    public ResultDto deleteUser(Integer id) {
        boolean success = userService.removeById(id);
        return success ? ResultDto.ok().setMsg("删除成功") : ResultDto.error().setMsg("删除失败");
    }

    /**
     * 查询用户信息
     */
    @Operation(summary = "查询用户信息")
    @Parameter(name = "id", description = "用户ID", required = true)
    @GetMapping("/user/get")
    public ResultDto getUser(Integer id) {
        User user = userService.getById(id);
        return user != null ? ResultDto.ok().setData(UserVO.from(user)) : ResultDto.error().setMsg("用户不存在");
    }

    /**
     * 分页查询用户列表
     */
    @Operation(summary = "分页查询用户列表")
    @Parameters({
        @Parameter(name = "pageNum", description = "页码", required = true),
        @Parameter(name = "pageSize", description = "每页数量", required = true),
        @Parameter(name = "username", description = "用户名模糊查询")
    })
    @GetMapping("/user/list")
    public ResultDto getUserList(
            @RequestParam Integer pageNum,
            @RequestParam Integer pageSize,
            @RequestParam(required = false) String username) {
        Page<User> page = new Page<>(pageNum, pageSize);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (StringUtils.isNotBlank(username)) {
            queryWrapper.like("username", username);
        }
        Page<User> userPage = userService.page(page, queryWrapper);
        // 转 UserVO 列表，不暴露敏感字段
        List<UserVO> voList = userPage.getRecords().stream()
                .map(UserVO::from)
                .collect(Collectors.toList());
        return ResultDto.ok()
                .setMsg("查询成功")
                .setData(voList);
    }
    /**
     * 登录成功：生成 token 并返回安全视图
     */
    private ResultDto loginSuccess(User user) {
        String token = JwtUtil.generateToken(user.getId());
        Map<String, Object> data = new HashMap<>();
        data.put("user", UserVO.from(user));
        data.put("token", token);
        return ResultDto.ok().setMsg("登录成功").setData(data);
    }
}
