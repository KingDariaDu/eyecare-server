package com.dby.eyecareserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.SurveySubmitRequest;
import com.dby.eyecareserver.entity.Survey;
import com.dby.eyecareserver.vo.SurveyVO;

import java.util.List;

/**
 * 视力健康问卷业务接口（独立于检测结果）。
 */
public interface SurveyService extends IService<Survey> {

    SurveyVO submit(Integer userId, SurveySubmitRequest req);

    List<SurveyVO> mine(Integer userId);

    PageResult<SurveyVO> pageAll(PageQuery query);
}
