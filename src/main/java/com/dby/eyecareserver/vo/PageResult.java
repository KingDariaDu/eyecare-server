package com.dby.eyecareserver.vo;

import lombok.Data;
import java.util.List;

/**
 * 统一分页结果封装
 * @param <T> 记录类型
 */
@Data
public class PageResult<T> {
    private List<T> records;
    private long total;
    private long current;
    private long size;

    public static <T> PageResult<T> of(List<T> records, long total, long current, long size) {
        PageResult<T> r = new PageResult<>();
        r.setRecords(records);
        r.setTotal(total);
        r.setCurrent(current);
        r.setSize(size);
        return r;
    }
}
