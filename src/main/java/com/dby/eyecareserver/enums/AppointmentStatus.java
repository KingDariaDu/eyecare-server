package com.dby.eyecareserver.enums;

import lombok.Getter;

/**
 * 预约状态机：
 * <pre>
 *   0 待确认 --确认--> 1 已确认 --录入结果--> 2 已完成
 *      |                 |
 *      +-----取消--------+--> 3 已取消
 * </pre>
 */
@Getter
public enum AppointmentStatus {
    PENDING(0, "待确认"),
    CONFIRMED(1, "已确认"),
    COMPLETED(2, "已完成"),
    CANCELLED(3, "已取消");

    private final int code;
    private final String label;

    AppointmentStatus(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static AppointmentStatus of(Integer code) {
        if (code == null) return PENDING;
        for (AppointmentStatus s : values()) {
            if (s.code == code) return s;
        }
        return null;
    }

    public static String labelOf(Integer code) {
        AppointmentStatus s = of(code);
        return s == null ? "未知" : s.label;
    }
}
