package com.dby.eyecareserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dby.eyecareserver.common.BusinessException;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.ResultCreateRequest;
import com.dby.eyecareserver.entity.Appointment;
import com.dby.eyecareserver.entity.Exam;
import com.dby.eyecareserver.entity.Result;
import com.dby.eyecareserver.entity.User;
import com.dby.eyecareserver.enums.AppointmentStatus;
import com.dby.eyecareserver.mapper.AppointmentMapper;
import com.dby.eyecareserver.mapper.ExamMapper;
import com.dby.eyecareserver.mapper.ResultMapper;
import com.dby.eyecareserver.mapper.UserMapper;
import com.dby.eyecareserver.service.ResultService;
import com.dby.eyecareserver.vo.ResultVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 检测结果业务实现：录入校验（预约归属、项目一致、状态合法、视力范围由 DTO 保证）、趋势查询。
 */
@Service
public class ResultServiceImpl extends ServiceImpl<ResultMapper, Result> implements ResultService {

    private static final Logger log = LoggerFactory.getLogger(ResultServiceImpl.class);
    private static final ObjectMapper JSON = new ObjectMapper();

    private final AppointmentMapper appointmentMapper;
    private final ExamMapper examMapper;
    private final UserMapper userMapper;

    public ResultServiceImpl(AppointmentMapper appointmentMapper, ExamMapper examMapper, UserMapper userMapper) {
        this.appointmentMapper = appointmentMapper;
        this.examMapper = examMapper;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultVO create(Integer operatorId, boolean admin, ResultCreateRequest req) {
        Appointment appointment = appointmentMapper.selectById(req.getAppointmentId());
        if (appointment == null) {
            throw BusinessException.notFound("预约不存在");
        }
        if (!admin && !appointment.getUserId().equals(operatorId)) {
            throw BusinessException.forbidden("只能为自己的预约录入检测结果");
        }
        if (!appointment.getExamId().equals(req.getExamId())) {
            throw BusinessException.badRequest("检查项目与预约项目不一致");
        }
        AppointmentStatus status = AppointmentStatus.of(appointment.getStatus());
        if (status != AppointmentStatus.CONFIRMED && status != AppointmentStatus.COMPLETED) {
            throw BusinessException.badRequest("当前预约状态为「" + AppointmentStatus.labelOf(appointment.getStatus())
                    + "」，仅已确认或已完成的预约可录入结果");
        }
        if (req.getData() != null && !req.getData().isBlank()) {
            try {
                JSON.readTree(req.getData());
            } catch (Exception e) {
                throw BusinessException.badRequest("扩展数据需为合法 JSON");
            }
        }

        // 幂等：同一预约重复录入时覆盖原结果
        Result existing = getOne(new LambdaQueryWrapper<Result>()
                .eq(Result::getAppointmentId, req.getAppointmentId())
                .last("LIMIT 1"));
        Result result = existing == null ? new Result() : existing;
        result.setAppointmentId(req.getAppointmentId());
        result.setExamId(req.getExamId());
        result.setLeftEye(req.getLeftEye());
        result.setRightEye(req.getRightEye());
        result.setData(req.getData());
        result.setRemark(req.getRemark());
        result.setOperatorId(operatorId);
        result.setExamTime(new Date());
        if (existing == null) {
            save(result);
        } else {
            updateById(result);
        }

        if (status == AppointmentStatus.CONFIRMED) {
            appointment.setStatus(AppointmentStatus.COMPLETED.getCode());
            appointmentMapper.updateById(appointment);
        }
        log.info("录入检测结果: appointmentId={} operatorId={} left={} right={}",
                req.getAppointmentId(), operatorId, req.getLeftEye(), req.getRightEye());

        return assemble(result);
    }

    @Override
    public PageResult<ResultVO> pageMine(Integer userId, PageQuery query) {
        IPage<Result> page = baseMapper.pageByUser(query.toPage(), userId);
        List<ResultVO> records = assembleBatch(page.getRecords());
        PageResult<ResultVO> result = new PageResult<>();
        result.setRecords(records);
        result.setTotal(page.getTotal());
        result.setPageNum(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setPages(page.getPages());
        return result;
    }

    @Override
    public PageResult<ResultVO> pageAll(PageQuery query, Integer examId) {
        LambdaQueryWrapper<Result> wrapper = new LambdaQueryWrapper<Result>();
        if (examId != null) {
            wrapper.eq(Result::getExamId, examId);
        }
        if (query.hasKeyword()) {
            String kw = query.trimmedKeyword();
            List<Integer> userIds = userMapper.selectList(new LambdaQueryWrapper<User>()
                            .select(User::getId)
                            .and(w -> w.like(User::getUsername, kw)
                                    .or().like(User::getName, kw)
                                    .or().like(User::getPhone, kw)))
                    .stream().map(User::getId).collect(Collectors.toList());
            List<Integer> appointmentIds = userIds.isEmpty() ? new ArrayList<>()
                    : appointmentMapper.selectList(new LambdaQueryWrapper<Appointment>()
                            .select(Appointment::getId)
                            .in(Appointment::getUserId, userIds))
                    .stream().map(Appointment::getId).collect(Collectors.toList());
            if (appointmentIds.isEmpty()) {
                return PageResult.empty(query.toPage().getCurrent(), query.toPage().getSize());
            }
            wrapper.in(Result::getAppointmentId, appointmentIds);
        }
        wrapper.orderByDesc(Result::getExamTime).orderByDesc(Result::getId);
        IPage<Result> page = page(query.toPage(), wrapper);
        List<ResultVO> records = assembleBatch(page.getRecords());
        PageResult<ResultVO> result = new PageResult<>();
        result.setRecords(records);
        result.setTotal(page.getTotal());
        result.setPageNum(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setPages(page.getPages());
        return result;
    }

    @Override
    public List<ResultVO> trend(Integer userId, Integer examId) {
        int targetExam = examId == null ? 1 : examId;
        List<Result> list = baseMapper.selectTrend(userId, targetExam);
        return assembleBatch(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer operatorId, boolean admin, Integer resultId) {
        Result result = getById(resultId);
        if (result == null) {
            throw BusinessException.notFound("检测结果不存在");
        }
        if (!admin && !operatorId.equals(result.getOperatorId())) {
            throw BusinessException.forbidden("只能删除自己录入的检测结果");
        }
        removeById(resultId);
    }

    private ResultVO assemble(Result r) {
        ResultVO vo = ResultVO.from(r);
        Exam exam = examMapper.selectById(r.getExamId());
        if (exam != null) {
            vo.setExamName(exam.getName());
        }
        Appointment appointment = appointmentMapper.selectById(r.getAppointmentId());
        if (appointment != null) {
            vo.setUserId(appointment.getUserId());
            User user = userMapper.selectById(appointment.getUserId());
            if (user != null) {
                vo.setUsername(user.getName() != null && !user.getName().isBlank() ? user.getName() : user.getUsername());
            }
        }
        return vo;
    }

    private List<ResultVO> assembleBatch(List<Result> list) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        List<Integer> examIds = list.stream().map(Result::getExamId).distinct().collect(Collectors.toList());
        Map<Integer, String> examNames = examMapper.selectBatchIds(examIds).stream()
                .collect(Collectors.toMap(Exam::getId, Exam::getName, (a, b) -> a));

        // 结果表不存用户ID，通过预约反查，批量查询避免 N+1
        List<Integer> appointmentIds = list.stream().map(Result::getAppointmentId).distinct().collect(Collectors.toList());
        Map<Integer, Integer> appointmentUsers = appointmentMapper.selectBatchIds(appointmentIds).stream()
                .filter(a -> a.getUserId() != null)
                .collect(Collectors.toMap(Appointment::getId, Appointment::getUserId, (a, b) -> a));
        List<Integer> userIds = appointmentUsers.values().stream().distinct().collect(Collectors.toList());
        Map<Integer, String> userNames = userIds.isEmpty() ? new HashMap<>()
                : userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId,
                        u -> u.getName() != null && !u.getName().isBlank() ? u.getName() : u.getUsername(),
                        (a, b) -> a));

        List<ResultVO> out = new ArrayList<>(list.size());
        for (Result r : list) {
            ResultVO vo = ResultVO.from(r);
            vo.setExamName(examNames.get(r.getExamId()));
            Integer uid = appointmentUsers.get(r.getAppointmentId());
            vo.setUserId(uid);
            vo.setUsername(userNames.get(uid));
            out.add(vo);
        }
        return out;
    }
}
