package com.dby.eyecareserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.MessageCreateRequest;
import com.dby.eyecareserver.entity.Message;
import com.dby.eyecareserver.vo.MessageVO;

/**
 * 留言业务接口。
 */
public interface MessageService extends IService<Message> {

    MessageVO create(Integer userId, MessageCreateRequest req);

    PageResult<MessageVO> pageMine(Integer userId, PageQuery query);

    PageResult<MessageVO> pageAll(PageQuery query, Integer status);

    MessageVO reply(Integer id, String reply);

    void delete(Integer operatorId, boolean admin, Integer id);
}
