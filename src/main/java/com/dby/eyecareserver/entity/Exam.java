package com.dby.eyecareserver.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import lombok.Data;

/**
 * 检查项目表实体。
 */
@Data
@TableName("exam")
public class Exam implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 检测项目ID，主键，自增 */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 检测项目名称 */
    private String name;

    /** 检测项目描述 */
    private String description;
}
