package com.dby.eyecareserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.ChangePasswordRequest;
import com.dby.eyecareserver.dto.RegisterRequest;
import com.dby.eyecareserver.dto.ResetPasswordRequest;
import com.dby.eyecareserver.dto.UpdateProfileRequest;
import com.dby.eyecareserver.entity.User;
import com.dby.eyecareserver.vo.UserVO;

/**
 * 用户业务接口。
 */
public interface UserService extends IService<User> {

    /** 注册新用户（用户名唯一、密码 BCrypt） */
    User register(RegisterRequest req);

    /** 校验用户名密码；成功返回用户，失败抛业务异常 */
    User authenticate(String username, String password);

    /** 凭用户名 + 手机号重置密码 */
    void resetPassword(ResetPasswordRequest req);

    /** 更新当前登录用户资料（只允许改自己） */
    UserVO updateProfile(Integer userId, UpdateProfileRequest req);

    /** 修改自己的密码（需校验旧密码） */
    void changePassword(Integer userId, ChangePasswordRequest req);

    /** 管理端分页查询用户 */
    PageResult<UserVO> pageUsers(PageQuery query);

    /** 管理端删除用户（不允许删除自己） */
    void deleteUser(Integer operatorId, Integer targetId);

    /** 按ID取用户，不存在抛 404 */
    User getOrThrow(Integer id);
}
