package com.dby.eyecareserver.vo;

import com.dby.eyecareserver.common.DateFormats;
import com.dby.eyecareserver.entity.Appointment;
import com.dby.eyecareserver.enums.AppointmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 预约视图：带上项目名称、用户名称与状态文案，前端可直接展示 */
@Data
@Schema(description = "预约信息")
public class AppointmentVO {

    private Integer id;
    private Integer userId;
    private String username;
    private Integer examId;
    private String examName;
    private String appointmentTime;
    private Integer status;
    private String statusText;
    private String remark;
    private String createTime;

    public static AppointmentVO from(Appointment a) {
        if (a == null) return null;
        AppointmentVO vo = new AppointmentVO();
        vo.setId(a.getId());
        vo.setUserId(a.getUserId());
        vo.setExamId(a.getExamId());
        vo.setAppointmentTime(DateFormats.date(a.getAppointmentTime()));
        vo.setStatus(a.getStatus());
        vo.setStatusText(AppointmentStatus.labelOf(a.getStatus()));
        vo.setRemark(a.getRemark());
        vo.setCreateTime(DateFormats.dateTime(a.getCreateTime()));
        return vo;
    }
}
