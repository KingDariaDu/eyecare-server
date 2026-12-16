package com.dby.eyecareserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.SurveySubmitRequest;
import com.dby.eyecareserver.entity.Survey;
import com.dby.eyecareserver.entity.User;
import com.dby.eyecareserver.mapper.SurveyMapper;
import com.dby.eyecareserver.mapper.UserMapper;
import com.dby.eyecareserver.service.SurveyService;
import com.dby.eyecareserver.vo.SurveyVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 视力健康问卷业务实现。
 */
@Service
public class SurveyServiceImpl extends ServiceImpl<SurveyMapper, Survey> implements SurveyService {

    private static final Logger log = LoggerFactory.getLogger(SurveyServiceImpl.class);

    private final UserMapper userMapper;

    public SurveyServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SurveyVO submit(Integer userId, SurveySubmitRequest req) {
        Survey survey = new Survey();
        survey.setUserId(userId);
        survey.setDeviceHours(req.getDeviceHours());
        survey.setWearGlasses(req.getWearGlasses());
        survey.setRegularCheck(req.getRegularCheck());
        survey.setLateNight(req.getLateNight());
        survey.setRemark(req.getRemark());
        save(survey);
        log.info("提交问卷: userId={} surveyId={}", userId, survey.getId());
        return SurveyVO.from(survey);
    }

    @Override
    public List<SurveyVO> mine(Integer userId) {
        List<Survey> list = list(new LambdaQueryWrapper<Survey>()
                .eq(Survey::getUserId, userId)
                .orderByDesc(Survey::getId)
                .last("LIMIT 20"));
        return assemble(list);
    }

    @Override
    public PageResult<SurveyVO> pageAll(PageQuery query) {
        LambdaQueryWrapper<Survey> wrapper = new LambdaQueryWrapper<>();
        if (query.hasKeyword()) {
            String kw = query.trimmedKeyword();
            List<Integer> userIds = userMapper.selectList(new LambdaQueryWrapper<User>()
                            .select(User::getId)
                            .and(w -> w.like(User::getUsername, kw)
                                    .or().like(User::getName, kw)
                                    .or().like(User::getPhone, kw)))
                    .stream().map(User::getId).collect(Collectors.toList());
            if (userIds.isEmpty()) {
                return PageResult.empty(query.toPage().getCurrent(), query.toPage().getSize());
            }
            wrapper.in(Survey::getUserId, userIds);
        }
        wrapper.orderByDesc(Survey::getId);
        IPage<Survey> page = page(query.toPage(), wrapper);
        PageResult<SurveyVO> result = new PageResult<>();
        result.setRecords(assemble(page.getRecords()));
        result.setTotal(page.getTotal());
        result.setPageNum(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setPages(page.getPages());
        return result;
    }

    /** 批量补齐用户名，避免 N+1 */
    private List<SurveyVO> assemble(List<Survey> list) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        List<Integer> userIds = list.stream().map(Survey::getUserId).distinct().collect(Collectors.toList());
        Map<Integer, String> names = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId,
                        u -> u.getName() != null && !u.getName().isBlank() ? u.getName() : u.getUsername(),
                        (a, b) -> a));
        List<SurveyVO> out = new ArrayList<>(list.size());
        for (Survey s : list) {
            SurveyVO vo = SurveyVO.from(s);
            vo.setUsername(names.get(s.getUserId()));
            out.add(vo);
        }
        return out;
    }
}
