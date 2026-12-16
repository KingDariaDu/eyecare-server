package com.dby.eyecareserver.vo;

import com.dby.eyecareserver.entity.Exam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 检查项目视图 */
@Data
@Schema(description = "检查项目")
public class ExamVO {

    private Integer id;
    private String name;
    private String description;

    public static ExamVO from(Exam e) {
        if (e == null) return null;
        ExamVO vo = new ExamVO();
        vo.setId(e.getId());
        vo.setName(e.getName());
        vo.setDescription(e.getDescription());
        return vo;
    }
}
