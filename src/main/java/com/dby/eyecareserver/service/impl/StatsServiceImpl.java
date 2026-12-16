package com.dby.eyecareserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dby.eyecareserver.entity.Appointment;
import com.dby.eyecareserver.entity.Message;
import com.dby.eyecareserver.entity.Result;
import com.dby.eyecareserver.entity.Survey;
import com.dby.eyecareserver.enums.AppointmentStatus;
import com.dby.eyecareserver.mapper.AppointmentMapper;
import com.dby.eyecareserver.mapper.MessageMapper;
import com.dby.eyecareserver.mapper.ResultMapper;
import com.dby.eyecareserver.mapper.SurveyMapper;
import com.dby.eyecareserver.mapper.UserMapper;
import com.dby.eyecareserver.service.StatsService;
import com.dby.eyecareserver.vo.StatsVO;
import org.springframework.stereotype.Service;

/**
 * 统计业务实现：基于状态计数，使用索引列（status / user_id）聚合。
 */
@Service
public class StatsServiceImpl implements StatsService {

    private final UserMapper userMapper;
    private final AppointmentMapper appointmentMapper;
    private final ResultMapper resultMapper;
    private final MessageMapper messageMapper;
    private final SurveyMapper surveyMapper;

    public StatsServiceImpl(UserMapper userMapper, AppointmentMapper appointmentMapper,
                            ResultMapper resultMapper, MessageMapper messageMapper, SurveyMapper surveyMapper) {
        this.userMapper = userMapper;
        this.appointmentMapper = appointmentMapper;
        this.resultMapper = resultMapper;
        this.messageMapper = messageMapper;
        this.surveyMapper = surveyMapper;
    }

    @Override
    public StatsVO overview() {
        StatsVO vo = new StatsVO();
        vo.setUserCount(userMapper.selectCount(null));
        fillAppointmentStats(vo, null);
        return vo;
    }

    @Override
    public StatsVO mine(Integer userId) {
        StatsVO vo = new StatsVO();
        fillAppointmentStats(vo, userId);
        return vo;
    }

    private void fillAppointmentStats(StatsVO vo, Integer userId) {
        long pending = countAppointments(userId, AppointmentStatus.PENDING.getCode());
        long confirmed = countAppointments(userId, AppointmentStatus.CONFIRMED.getCode());
        long completed = countAppointments(userId, AppointmentStatus.COMPLETED.getCode());
        long cancelled = countAppointments(userId, AppointmentStatus.CANCELLED.getCode());
        vo.setPendingCount(pending);
        vo.setConfirmedCount(confirmed);
        vo.setCompletedCount(completed);
        vo.setCancelledCount(cancelled);
        vo.setAppointmentCount(pending + confirmed + completed + cancelled);

        long resultCount = userId == null
                ? resultMapper.selectCount(null)
                : resultMapper.selectCount(new LambdaQueryWrapper<Result>()
                        .in(Result::getAppointmentId, appointmentIdsOfUser(userId)));
        vo.setResultCount(resultCount);

        long messageCount = userId == null
                ? messageMapper.selectCount(null)
                : messageMapper.selectCount(new LambdaQueryWrapper<Message>().eq(Message::getUserId, userId));
        vo.setMessageCount(messageCount);

        long unreplied = userId == null
                ? messageMapper.selectCount(new LambdaQueryWrapper<Message>().eq(Message::getStatus, 0))
                : messageMapper.selectCount(new LambdaQueryWrapper<Message>()
                        .eq(Message::getUserId, userId).eq(Message::getStatus, 0));
        vo.setUnrepliedMessageCount(unreplied);

        long surveyCount = userId == null
                ? surveyMapper.selectCount(null)
                : surveyMapper.selectCount(new LambdaQueryWrapper<Survey>().eq(Survey::getUserId, userId));
        vo.setSurveyCount(surveyCount);
    }

    private long countAppointments(Integer userId, int status) {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getStatus, status);
        if (userId != null) {
            wrapper.eq(Appointment::getUserId, userId);
        }
        return appointmentMapper.selectCount(wrapper);
    }

    /** 用户所有预约ID（用户结果数统计用；个人数据量小，可接受） */
    private java.util.List<Integer> appointmentIdsOfUser(Integer userId) {
        java.util.List<Integer> ids = new java.util.ArrayList<>();
        for (Appointment a : appointmentMapper.selectList(new LambdaQueryWrapper<Appointment>()
                .select(Appointment::getId).eq(Appointment::getUserId, userId))) {
            ids.add(a.getId());
        }
        if (ids.isEmpty()) ids.add(-1); // 避免 IN 空集合
        return ids;
    }
}
