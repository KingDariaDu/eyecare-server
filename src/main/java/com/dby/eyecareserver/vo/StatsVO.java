package com.dby.eyecareserver.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 统计视图：既用于管理端总览，也用于"我的"个人统计（未使用字段为 null） */
@Data
@Schema(description = "统计数据")
public class StatsVO {

    @Schema(description = "用户总数（仅管理端）")
    private Long userCount;

    @Schema(description = "预约总数")
    private Long appointmentCount;

    @Schema(description = "待确认数")
    private Long pendingCount;

    @Schema(description = "已确认数")
    private Long confirmedCount;

    @Schema(description = "已完成数")
    private Long completedCount;

    @Schema(description = "已取消数")
    private Long cancelledCount;

    @Schema(description = "结果条数")
    private Long resultCount;

    @Schema(description = "留言条数")
    private Long messageCount;

    @Schema(description = "未回复留言数")
    private Long unrepliedMessageCount;

    @Schema(description = "问卷份数")
    private Long surveyCount;
}
