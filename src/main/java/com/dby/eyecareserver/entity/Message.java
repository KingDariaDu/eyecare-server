package com.dby.eyecareserver.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 留言表实体。status：0未回复 / 1已回复。
 */
@Data
@TableName("message")
public class Message implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 留言ID，主键，自增 */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 用户ID，外键关联用户表 */
    private Integer userId;

    /** 留言内容 */
    private String content;

    /** 状态：0未回复 1已回复 */
    private Integer status;

    /** 管理员回复 */
    private String reply;

    /** 回复时间 */
    private Date replyTime;

    /** 留言时间 */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
}
