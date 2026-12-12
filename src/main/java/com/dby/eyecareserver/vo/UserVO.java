package com.dby.eyecareserver.vo;

import com.dby.eyecareserver.entity.User;
import lombok.Data;

/**
 * 用户视图对象 (VO)
 * <p>
 * 返回给前端时不暴露 password / token, 只暴露安全字段。
 * 通过静态工厂 from() 从实体转换。
 * </p>
 */
@Data
public class UserVO {
    private Integer id;
    private String username;
    private String name;
    private String gender;
    private Integer age;
    private String phone;
    private String email;
    private java.util.Date registerTime;

    /** 由 User 实体安全转换 */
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
        vo.setRegisterTime(u.getRegisterTime());
        return vo;
    }
}
