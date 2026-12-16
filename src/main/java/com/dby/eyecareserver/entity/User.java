package com.dby.eyecareserver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 用户表实体。
 * <p>password 存 BCrypt 哈希；role 区分普通用户与管理员（USER / ADMIN）。</p>
 */
@Data
@TableName("user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID，主键，自增 */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 用户名，唯一索引 */
    private String username;

    /** 密码，BCrypt 加密存储 */
    private String password;

    /** 用户真实姓名 */
    private String name;

    /** 性别 */
    private String gender;

    /** 年龄 */
    private Integer age;

    /** 电话号码 */
    private String phone;

    /** 电子邮箱 */
    private String email;

    /** 角色：USER / ADMIN */
    private String role;

    /** 注册时间 */
    private Date registerTime;

    /** 旧版加密盐字段（已废弃，仅用于兼容历史 MD5 数据） */
    private String token;
}
