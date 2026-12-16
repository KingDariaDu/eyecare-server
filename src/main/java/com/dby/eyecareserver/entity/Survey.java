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
 * 视力健康调查问卷实体（独立表，不再复用 result 表）。
 * <p>wearGlasses / regularCheck / lateNight 用 0/1 表示否/是，便于统计。</p>
 */
@Data
@TableName("survey")
public class Survey implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 问卷ID，主键，自增 */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 用户ID */
    private Integer userId;

    /** 每日电子设备使用时长（小时） */
    private Double deviceHours;

    /** 是否戴眼镜：0否 1是 */
    private Integer wearGlasses;

    /** 是否定期检查视力：0否 1是 */
    private Integer regularCheck;

    /** 是否经常熬夜使用电子设备：0否 1是 */
    private Integer lateNight;

    /** 补充说明 */
    private String remark;

    /** 提交时间 */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
}
