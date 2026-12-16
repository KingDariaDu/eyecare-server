package com.dby.eyecareserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dby.eyecareserver.common.BusinessException;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.ExamSaveRequest;
import com.dby.eyecareserver.entity.Exam;
import com.dby.eyecareserver.mapper.ExamMapper;
import com.dby.eyecareserver.service.ExamService;
import com.dby.eyecareserver.vo.ExamVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 检查项目业务实现。
 */
@Service
public class ExamServiceImpl extends ServiceImpl<ExamMapper, Exam> implements ExamService {

    @Override
    public List<ExamVO> listAll() {
        List<Exam> list = list(new LambdaQueryWrapper<Exam>().orderByAsc(Exam::getId));
        return list.stream().map(ExamVO::from).collect(Collectors.toList());
    }

    @Override
    public PageResult<ExamVO> pageExams(PageQuery query) {
        LambdaQueryWrapper<Exam> wrapper = new LambdaQueryWrapper<>();
        if (query.hasKeyword()) {
            wrapper.like(Exam::getName, query.trimmedKeyword());
        }
        wrapper.orderByAsc(Exam::getId);
        IPage<Exam> page = page(query.toPage(), wrapper);
        return PageResult.map(page, ExamVO::from);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExamVO create(ExamSaveRequest req) {
        checkNameUnique(req.getName(), null);
        Exam exam = new Exam();
        exam.setName(req.getName().trim());
        exam.setDescription(req.getDescription());
        save(exam);
        return ExamVO.from(exam);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExamVO update(Integer id, ExamSaveRequest req) {
        Exam exam = getOrThrow(id);
        checkNameUnique(req.getName(), id);
        exam.setName(req.getName().trim());
        exam.setDescription(req.getDescription());
        updateById(exam);
        return ExamVO.from(exam);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id) {
        getOrThrow(id);
        removeById(id);
    }

    @Override
    public Exam getOrThrow(Integer id) {
        if (id == null) {
            throw BusinessException.badRequest("检查项目ID不能为空");
        }
        Exam exam = getById(id);
        if (exam == null) {
            throw BusinessException.notFound("检查项目不存在");
        }
        return exam;
    }

    private void checkNameUnique(String name, Integer excludeId) {
        LambdaQueryWrapper<Exam> wrapper = new LambdaQueryWrapper<Exam>().eq(Exam::getName, name.trim());
        if (excludeId != null) {
            wrapper.ne(Exam::getId, excludeId);
        }
        if (count(wrapper) > 0) {
            throw BusinessException.conflict("检查项目名称已存在");
        }
    }
}
