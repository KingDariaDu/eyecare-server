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
 * 预约表实体。
 * <p>status 取值见 {@link com.dby.eyecareserver.enums.AppointmentStatus}：0待确认/1已确认/2已完成/3已取消。</p>
 */
@Data
@TableName("appointment")
public class Appointment implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 预约ID，主键，自增 */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 用户ID，外键关联用户表 */
    private Integer userId;

    /** 检测项目ID，外键关联检测项目表 */
    private Integer examId;

    /** 预约日期 */
    private Date appointmentTime;

    /** 预约状态：0待确认 1已确认 2已完成 3已取消 */
    private Integer status;

    /** 用户备注（预约诉求） */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
