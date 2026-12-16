package com.dby.eyecareserver.vo;

import com.dby.eyecareserver.common.DateFormats;
import com.dby.eyecareserver.entity.Survey;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 问卷视图 */
@Data
@Schema(description = "问卷信息")
public class SurveyVO {

    private Integer id;
    private Integer userId;
    private String username;
    private Double deviceHours;
    private Integer wearGlasses;
    private Integer regularCheck;
    private Integer lateNight;
    private String remark;
    private String createTime;

    public static SurveyVO from(Survey s) {
        if (s == null) return null;
        SurveyVO vo = new SurveyVO();
        vo.setId(s.getId());
        vo.setUserId(s.getUserId());
        vo.setDeviceHours(s.getDeviceHours());
        vo.setWearGlasses(s.getWearGlasses());
        vo.setRegularCheck(s.getRegularCheck());
        vo.setLateNight(s.getLateNight());
        vo.setRemark(s.getRemark());
        vo.setCreateTime(DateFormats.dateTime(s.getCreateTime()));
        return vo;
    }
}
