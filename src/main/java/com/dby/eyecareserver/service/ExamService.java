package com.dby.eyecareserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.ExamSaveRequest;
import com.dby.eyecareserver.entity.Exam;
import com.dby.eyecareserver.vo.ExamVO;

import java.util.List;

/**
 * 检查项目业务接口。
 */
public interface ExamService extends IService<Exam> {

    /** 全部项目（按ID升序），用于预约页选择器 */
    List<ExamVO> listAll();

    /** 分页查询（管理端） */
    PageResult<ExamVO> pageExams(PageQuery query);

    ExamVO create(ExamSaveRequest req);

    ExamVO update(Integer id, ExamSaveRequest req);

    void delete(Integer id);

    Exam getOrThrow(Integer id);
}
