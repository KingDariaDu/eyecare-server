package com.dby.eyecareserver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dby.eyecareserver.entity.Result;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 检测结果 Mapper：除通用 CRUD 外，提供按用户关联查询。
 */
public interface ResultMapper extends BaseMapper<Result> {

    /** 分页查询某用户的检测结果（按检测时间倒序） */
    @Select("SELECT r.* FROM `result` r JOIN appointment a ON r.appointment_id = a.id "
            + "WHERE a.user_id = #{userId} ORDER BY r.exam_time DESC, r.id DESC")
    IPage<Result> pageByUser(IPage<Result> page, @Param("userId") Integer userId);

    /** 查询某用户某项目的视力趋势（按检测时间正序） */
    @Select("SELECT r.* FROM `result` r JOIN appointment a ON r.appointment_id = a.id "
            + "WHERE a.user_id = #{userId} AND r.exam_id = #{examId} ORDER BY r.exam_time ASC, r.id ASC")
    List<Result> selectTrend(@Param("userId") Integer userId, @Param("examId") Integer examId);
}
