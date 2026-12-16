package com.dby.eyecareserver.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 分页查询入参（所有列表接口统一使用）。
 * 对页码/页大小做了兜底：pageNum 最小 1，pageSize 限制在 1~100。
 */
@Data
@Schema(description = "分页查询参数")
public class PageQuery {

    @Schema(description = "页码，从 1 开始", defaultValue = "1")
    private long pageNum = 1;

    @Schema(description = "每页条数，最大 100", defaultValue = "10")
    private long pageSize = 10;

    @Schema(description = "可选关键字（用户名/项目名等模糊查询）")
    private String keyword;

    public long safePageNum() {
        return pageNum < 1 ? 1 : pageNum;
    }

    public long safePageSize() {
        if (pageSize < 1) return 10;
        return Math.min(pageSize, 100);
    }

    public boolean hasKeyword() {
        return keyword != null && !keyword.trim().isEmpty();
    }

    public String trimmedKeyword() {
        return keyword == null ? null : keyword.trim();
    }

    /** 转为 MyBatis-Plus 分页对象（需配合 MybatisPlusConfig 中的分页插件生效） */
    public <T> Page<T> toPage() {
        return new Page<>(safePageNum(), safePageSize());
    }
}
