package com.dby.eyecareserver.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;

/**
 * 检测结果表实体。
 * <p>核心指标结构化存储（左/右眼裸眼视力），data 字段保留 JSON 以扩展屈光度、眼轴等指标。</p>
 */
@Data
@TableName("result")
public class Result implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 检测结果ID，主键，自增 */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 预约ID，外键关联预约表 */
    private Integer appointmentId;

    /** 检测项目ID，外键关联检测项目表 */
    private Integer examId;

    /** 左眼裸眼视力（5分制，3.0~5.3） */
    private BigDecimal leftEye;

    /** 右眼裸眼视力（5分制，3.0~5.3） */
    private BigDecimal rightEye;

    /** 扩展检测数据（JSON），如屈光度、眼轴、眼压等 */
    private String data;

    /** 医生/录入人备注 */
    private String remark;

    /** 录入人ID */
    private Integer operatorId;

    /** 检测时间 */
    private Date examTime;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
}
