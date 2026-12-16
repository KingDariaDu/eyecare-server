package com.dby.eyecareserver.common;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 统一日期格式化工具（VO 层输出字符串，避免时区/序列化差异）。
 */
public final class DateFormats {

    private DateFormats() {
    }

    public static String date(Date d) {
        return d == null ? null : new SimpleDateFormat("yyyy-MM-dd").format(d);
    }

    public static String dateTime(Date d) {
        return d == null ? null : new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(d);
    }
}
