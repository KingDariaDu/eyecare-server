package com.dby.eyecareserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dby.eyecareserver.common.BusinessException;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.AppointmentCreateRequest;
import com.dby.eyecareserver.entity.Appointment;
import com.dby.eyecareserver.entity.Exam;
import com.dby.eyecareserver.entity.User;
import com.dby.eyecareserver.enums.AppointmentStatus;
import com.dby.eyecareserver.mapper.AppointmentMapper;
import com.dby.eyecareserver.mapper.ExamMapper;
import com.dby.eyecareserver.mapper.UserMapper;
import com.dby.eyecareserver.service.AppointmentService;
import com.dby.eyecareserver.vo.AppointmentVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 预约业务实现：创建校验（项目存在、日期不早于今天、同日同项目不重复）、状态流转、列表组装。
 */
@Service
public class AppointmentServiceImpl extends ServiceImpl<AppointmentMapper, Appointment> implements AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentServiceImpl.class);

    private final ExamMapper examMapper;
    private final UserMapper userMapper;

    public AppointmentServiceImpl(ExamMapper examMapper, UserMapper userMapper) {
        this.examMapper = examMapper;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppointmentVO create(Integer userId, AppointmentCreateRequest req) {
        Exam exam = examMapper.selectById(req.getExamId());
        if (exam == null) {
            throw BusinessException.notFound("检查项目不存在");
        }
        LocalDate day = req.getAppointmentTime();
        if (day.isBefore(LocalDate.now())) {
            throw BusinessException.badRequest("预约日期不能早于今天");
        }
        Date time = Date.from(day.atStartOfDay(ZoneId.systemDefault()).toInstant());

        long duplicate = count(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getUserId, userId)
                .eq(Appointment::getExamId, req.getExamId())
                .eq(Appointment::getAppointmentTime, time)
                .in(Appointment::getStatus, AppointmentStatus.PENDING.getCode(), AppointmentStatus.CONFIRMED.getCode()));
        if (duplicate > 0) {
            throw BusinessException.conflict("该日期已预约过同一检查项目，请勿重复预约");
        }

        Appointment appointment = new Appointment();
        appointment.setUserId(userId);
        appointment.setExamId(req.getExamId());
        appointment.setAppointmentTime(time);
        appointment.setStatus(AppointmentStatus.PENDING.getCode());
        appointment.setRemark(req.getRemark());
        save(appointment);
        log.info("创建预约: userId={} appointmentId={} examId={} date={}", userId, appointment.getId(), req.getExamId(), day);

        return assemble(List.of(appointment)).get(0);
    }

    @Override
    public PageResult<AppointmentVO> pageMine(Integer userId, PageQuery query) {
        IPage<Appointment> page = page(query.toPage(), new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getUserId, userId)
                .orderByDesc(Appointment::getAppointmentTime)
                .orderByDesc(Appointment::getId));
        List<AppointmentVO> records = assemble(page.getRecords());
        PageResult<AppointmentVO> result = new PageResult<>();
        result.setRecords(records);
        result.setTotal(page.getTotal());
        result.setPageNum(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setPages(page.getPages());
        return result;
    }

    @Override
    public PageResult<AppointmentVO> pageAll(PageQuery query, Integer status) {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Appointment::getStatus, status);
        }
        if (query.hasKeyword()) {
            List<Integer> matchedUserIds = findUserIds(query.trimmedKeyword());
            if (matchedUserIds.isEmpty()) {
                return PageResult.empty(query.toPage().getCurrent(), query.toPage().getSize());
            }
            wrapper.in(Appointment::getUserId, matchedUserIds);
        }
        wrapper.orderByDesc(Appointment::getAppointmentTime).orderByDesc(Appointment::getId);
        IPage<Appointment> page = page(query.toPage(), wrapper);
        List<AppointmentVO> records = assemble(page.getRecords());
        PageResult<AppointmentVO> result = new PageResult<>();
        result.setRecords(records);
        result.setTotal(page.getTotal());
        result.setPageNum(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setPages(page.getPages());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Integer operatorId, boolean admin, Integer appointmentId) {
        Appointment appointment = getOrThrow(appointmentId);
        if (!admin && !appointment.getUserId().equals(operatorId)) {
            throw BusinessException.forbidden("只能取消自己的预约");
        }
        AppointmentStatus current = AppointmentStatus.of(appointment.getStatus());
        if (current == AppointmentStatus.CANCELLED) {
            throw BusinessException.badRequest("该预约已取消");
        }
        if (current == AppointmentStatus.COMPLETED) {
            throw BusinessException.badRequest("已完成的预约不能取消");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED.getCode());
        updateById(appointment);
        log.info("取消预约: appointmentId={} operatorId={} admin={}", appointmentId, operatorId, admin);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirm(Integer appointmentId) {
        Appointment appointment = getOrThrow(appointmentId);
        AppointmentStatus current = AppointmentStatus.of(appointment.getStatus());
        if (current != AppointmentStatus.PENDING) {
            throw BusinessException.badRequest("只有待确认的预约可以确认，当前状态：" + AppointmentStatus.labelOf(appointment.getStatus()));
        }
        appointment.setStatus(AppointmentStatus.CONFIRMED.getCode());
        updateById(appointment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void complete(Integer appointmentId) {
        Appointment appointment = getOrThrow(appointmentId);
        AppointmentStatus current = AppointmentStatus.of(appointment.getStatus());
        if (current != AppointmentStatus.CONFIRMED) {
            throw BusinessException.badRequest("只有已确认的预约可以完成，当前状态：" + AppointmentStatus.labelOf(appointment.getStatus()));
        }
        appointment.setStatus(AppointmentStatus.COMPLETED.getCode());
        updateById(appointment);
    }

    @Override
    public Appointment getOrThrow(Integer id) {
        if (id == null) {
            throw BusinessException.badRequest("预约ID不能为空");
        }
        Appointment appointment = getById(id);
        if (appointment == null) {
            throw BusinessException.notFound("预约不存在");
        }
        return appointment;
    }

    /** 批量补全 examName / username，避免 N+1 查询 */
    /** 关键词检索用户：用户名 / 姓名 / 手机号任一匹配 */
    private List<Integer> findUserIds(String keyword) {
        return userMapper.selectList(new LambdaQueryWrapper<User>()
                        .select(User::getId)
                        .and(w -> w.like(User::getUsername, keyword)
                                .or().like(User::getName, keyword)
                                .or().like(User::getPhone, keyword)))
                .stream().map(User::getId).collect(Collectors.toList());
    }

    private List<AppointmentVO> assemble(List<Appointment> list) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        List<Integer> examIds = list.stream().map(Appointment::getExamId).distinct().collect(Collectors.toList());
        List<Integer> userIds = list.stream().map(Appointment::getUserId).distinct().collect(Collectors.toList());
        Map<Integer, String> examNames = examIds.isEmpty() ? new HashMap<>()
                : examMapper.selectBatchIds(examIds).stream()
                .collect(Collectors.toMap(Exam::getId, Exam::getName, (a, b) -> a));
        Map<Integer, String> usernames = userIds.isEmpty() ? new HashMap<>()
                : userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, User::getUsername, (a, b) -> a));

        List<AppointmentVO> result = new ArrayList<>(list.size());
        for (Appointment a : list) {
            AppointmentVO vo = AppointmentVO.from(a);
            vo.setExamName(examNames.get(a.getExamId()));
            vo.setUsername(usernames.get(a.getUserId()));
            result.add(vo);
        }
        return result;
    }
}
