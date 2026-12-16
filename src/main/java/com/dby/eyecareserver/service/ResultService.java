package com.dby.eyecareserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.ResultCreateRequest;
import com.dby.eyecareserver.entity.Result;
import com.dby.eyecareserver.vo.ResultVO;

import java.util.List;

/**
 * 检测结果业务接口。
 */
public interface ResultService extends IService<Result> {

    /** 录入/覆盖某次预约的检测结果（本人或管理员），成功后预约置为已完成 */
    ResultVO create(Integer operatorId, boolean admin, ResultCreateRequest req);

    /** 我的检测结果（分页） */
    PageResult<ResultVO> pageMine(Integer userId, PageQuery query);

    /** 管理端结果列表（分页，可按检查项目过滤） */
    PageResult<ResultVO> pageAll(PageQuery query, Integer examId);

    /** 视力趋势（按检测时间正序） */
    List<ResultVO> trend(Integer userId, Integer examId);

    /** 删除结果（管理员或本人） */
    void delete(Integer operatorId, boolean admin, Integer resultId);
}
