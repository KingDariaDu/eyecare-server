package com.dby.eyecareserver.vo;

import com.dby.eyecareserver.common.DateFormats;
import com.dby.eyecareserver.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户视图对象：不包含 password / token 等敏感字段。
 */
@Data
@Schema(description = "用户信息")
public class UserVO {

    private Integer id;
    private String username;
    private String name;
    private String gender;
    private Integer age;
    private String phone;
    private String email;
    private String role;
    private String roleText;
    private String registerTime;

    public static UserVO from(User u) {
        if (u == null) return null;
        UserVO vo = new UserVO();
        vo.setId(u.getId());
        vo.setUsername(u.getUsername());
        vo.setName(u.getName());
        vo.setGender(u.getGender());
        vo.setAge(u.getAge());
        vo.setPhone(u.getPhone());
        vo.setEmail(u.getEmail());
        vo.setRole(u.getRole());
        vo.setRoleText("ADMIN".equalsIgnoreCase(u.getRole()) ? "管理员" : "普通用户");
        vo.setRegisterTime(DateFormats.dateTime(u.getRegisterTime()));
        return vo;
    }
}
