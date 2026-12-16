package com.dby.eyecareserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import cn.hutool.crypto.SecureUtil;
import com.dby.eyecareserver.common.BusinessException;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.ChangePasswordRequest;
import com.dby.eyecareserver.dto.RegisterRequest;
import com.dby.eyecareserver.dto.ResetPasswordRequest;
import com.dby.eyecareserver.dto.UpdateProfileRequest;
import com.dby.eyecareserver.entity.User;
import com.dby.eyecareserver.enums.Role;
import com.dby.eyecareserver.mapper.UserMapper;
import com.dby.eyecareserver.service.UserService;
import com.dby.eyecareserver.vo.UserVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * 用户业务实现：注册、登录鉴权、资料维护、密码管理、管理端查询。
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User register(RegisterRequest req) {
        String username = req.getUsername().trim();
        long exists = count(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (exists > 0) {
            throw BusinessException.conflict("用户名已被占用");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(ENCODER.encode(req.getPassword()));
        user.setPhone(req.getPhone());
        user.setName(req.getName());
        user.setRole(Role.USER.name());
        user.setRegisterTime(new Date());
        if (!save(user)) {
            throw new BusinessException(com.dby.eyecareserver.common.ErrorCode.INTERNAL_ERROR, "注册失败，请稍后重试");
        }
        log.info("新用户注册成功: id={} username={}", user.getId(), user.getUsername());
        return user;
    }

    @Override
    public User authenticate(String username, String password) {
        User user = getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username.trim()));
        if (user == null) {
            // 不区分"用户不存在"和"密码错误"，避免账号枚举
            throw BusinessException.badRequest("用户名或密码错误");
        }
        if (ENCODER.matches(password, user.getPassword())) {
            return user;
        }
        // 兼容一期 MD5(password + salt) 数据：校验通过后自动升级为 BCrypt
        if (user.getToken() != null && !user.getToken().isEmpty()) {
            String legacy = SecureUtil.md5(password + user.getToken());
            if (legacy.equals(user.getPassword())) {
                user.setPassword(ENCODER.encode(password));
                user.setToken(null);
                updateById(user);
                log.info("用户 {} 的密码已从旧 MD5 升级为 BCrypt", user.getUsername());
                return user;
            }
        }
        throw BusinessException.badRequest("用户名或密码错误");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(ResetPasswordRequest req) {
        User user = getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, req.getUsername().trim())
                .eq(User::getPhone, req.getPhone()));
        if (user == null) {
            throw BusinessException.badRequest("用户名与手机号不匹配");
        }
        user.setPassword(ENCODER.encode(req.getNewPassword()));
        updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO updateProfile(Integer userId, UpdateProfileRequest req) {
        User user = getOrThrow(userId);
        if (req.getName() != null) user.setName(req.getName());
        if (req.getGender() != null) user.setGender(req.getGender());
        if (req.getAge() != null) user.setAge(req.getAge());
        if (req.getEmail() != null) user.setEmail(req.getEmail());
        if (req.getPhone() != null) user.setPhone(req.getPhone());
        updateById(user);
        return UserVO.from(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Integer userId, ChangePasswordRequest req) {
        User user = getOrThrow(userId);
        if (!ENCODER.matches(req.getOldPassword(), user.getPassword())) {
            throw BusinessException.badRequest("旧密码不正确");
        }
        if (req.getOldPassword().equals(req.getNewPassword())) {
            throw BusinessException.badRequest("新密码不能与旧密码相同");
        }
        user.setPassword(ENCODER.encode(req.getNewPassword()));
        updateById(user);
    }

    @Override
    public PageResult<UserVO> pageUsers(PageQuery query) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (query.hasKeyword()) {
            String kw = query.trimmedKeyword();
            wrapper.and(w -> w.like(User::getUsername, kw)
                    .or().like(User::getName, kw)
                    .or().like(User::getPhone, kw));
        }
        wrapper.orderByDesc(User::getId);
        IPage<User> page = page(query.toPage(), wrapper);
        return PageResult.map(page, UserVO::from);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Integer operatorId, Integer targetId) {
        if (targetId == null) {
            throw BusinessException.badRequest("用户ID不能为空");
        }
        if (targetId.equals(operatorId)) {
            throw BusinessException.badRequest("不能删除当前登录账号");
        }
        User target = getOrThrow(targetId);
        if (Role.isAdmin(target.getRole())) {
            throw BusinessException.forbidden("不能删除管理员账号");
        }
        // 外键 ON DELETE CASCADE 会级联清理该用户的预约/结果/留言/问卷
        removeById(targetId);
    }

    @Override
    public User getOrThrow(Integer id) {
        if (id == null) {
            throw BusinessException.badRequest("用户ID不能为空");
        }
        User user = getById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        return user;
    }
}
