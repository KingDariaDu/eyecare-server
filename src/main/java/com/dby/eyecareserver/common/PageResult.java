package com.dby.eyecareserver.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * 统一分页结果。records 为当前页数据，total 为总记录数，pages 为总页数。
 */
@Data
@Schema(description = "分页结果")
public class PageResult<T> {

    private List<T> records;
    private long total;
    private long pageNum;
    private long pageSize;
    private long pages;

    public static <T> PageResult<T> empty(long pageNum, long pageSize) {
        PageResult<T> r = new PageResult<>();
        r.records = new ArrayList<>();
        r.total = 0;
        r.pageNum = pageNum;
        r.pageSize = pageSize;
        r.pages = 0;
        return r;
    }

    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> r = new PageResult<>();
        r.records = page.getRecords();
        r.total = page.getTotal();
        r.pageNum = page.getCurrent();
        r.pageSize = page.getSize();
        r.pages = page.getPages();
        return r;
    }

    /** 把分页里的实体转换为 VO */
    public static <T, R> PageResult<R> map(IPage<T> page, Function<T, R> mapper) {
        PageResult<R> r = new PageResult<>();
        List<R> list = new ArrayList<>();
        for (T t : page.getRecords()) {
            list.add(mapper.apply(t));
        }
        r.records = list;
        r.total = page.getTotal();
        r.pageNum = page.getCurrent();
        r.pageSize = page.getSize();
        r.pages = page.getPages();
        return r;
    }
}
