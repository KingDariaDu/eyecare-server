package com.dby.eyecareserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.AppointmentCreateRequest;
import com.dby.eyecareserver.entity.Appointment;
import com.dby.eyecareserver.vo.AppointmentVO;

/**
 * 预约业务接口（状态机：0待确认 → 1已确认 → 2已完成；0/1 可 → 3已取消）。
 */
public interface AppointmentService extends IService<Appointment> {

    /** 当前用户创建预约 */
    AppointmentVO create(Integer userId, AppointmentCreateRequest req);

    /** 我的预约（分页） */
    PageResult<AppointmentVO> pageMine(Integer userId, PageQuery query);

    /** 管理端预约列表（分页，可按状态过滤） */
    PageResult<AppointmentVO> pageAll(PageQuery query, Integer status);

    /** 取消预约：本人或管理员；已完成/已取消不可取消 */
    void cancel(Integer operatorId, boolean admin, Integer appointmentId);

    /** 管理员确认预约：待确认 → 已确认 */
    void confirm(Integer appointmentId);

    /** 管理员完成预约：已确认 → 已完成 */
    void complete(Integer appointmentId);

    Appointment getOrThrow(Integer id);
}
