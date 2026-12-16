package com.dby.eyecareserver.vo;

import com.dby.eyecareserver.common.DateFormats;
import com.dby.eyecareserver.entity.Result;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/** 检测结果视图：带上项目名称，视力指标已结构化 */
@Data
@Schema(description = "检测结果")
public class ResultVO {

    private Integer id;
    private Integer appointmentId;
    private Integer userId;
    private String username;
    private Integer examId;
    private String examName;
    private BigDecimal leftEye;
    private BigDecimal rightEye;
    private String data;
    private String remark;
    private String examTime;

    public static ResultVO from(Result r) {
        if (r == null) return null;
        ResultVO vo = new ResultVO();
        vo.setId(r.getId());
        vo.setAppointmentId(r.getAppointmentId());
        vo.setExamId(r.getExamId());
        vo.setLeftEye(r.getLeftEye());
        vo.setRightEye(r.getRightEye());
        vo.setData(r.getData());
        vo.setRemark(r.getRemark());
        vo.setExamTime(DateFormats.dateTime(r.getExamTime()));
        return vo;
    }
}
