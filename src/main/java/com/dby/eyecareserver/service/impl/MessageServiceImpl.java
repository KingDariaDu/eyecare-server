package com.dby.eyecareserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dby.eyecareserver.common.BusinessException;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.MessageCreateRequest;
import com.dby.eyecareserver.entity.Message;
import com.dby.eyecareserver.entity.User;
import com.dby.eyecareserver.mapper.MessageMapper;
import com.dby.eyecareserver.mapper.UserMapper;
import com.dby.eyecareserver.service.MessageService;
import com.dby.eyecareserver.vo.MessageVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 留言业务实现：提交、我的留言、管理端分页/回复/删除。
 */
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    private final UserMapper userMapper;

    public MessageServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MessageVO create(Integer userId, MessageCreateRequest req) {
        Message message = new Message();
        message.setUserId(userId);
        message.setContent(req.getContent().trim());
        message.setStatus(0);
        save(message);
        return assemble(List.of(message)).get(0);
    }

    @Override
    public PageResult<MessageVO> pageMine(Integer userId, PageQuery query) {
        IPage<Message> page = page(query.toPage(), new LambdaQueryWrapper<Message>()
                .eq(Message::getUserId, userId)
                .orderByDesc(Message::getId));
        return buildPage(page);
    }

    @Override
    public PageResult<MessageVO> pageAll(PageQuery query, Integer status) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Message::getStatus, status);
        }
        if (query.hasKeyword()) {
            wrapper.like(Message::getContent, query.trimmedKeyword());
        }
        wrapper.orderByDesc(Message::getId);
        IPage<Message> page = page(query.toPage(), wrapper);
        return buildPage(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MessageVO reply(Integer id, String reply) {
        Message message = getOrThrow(id);
        message.setReply(reply.trim());
        message.setStatus(1);
        message.setReplyTime(new Date());
        updateById(message);
        return assemble(List.of(message)).get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer operatorId, boolean admin, Integer id) {
        Message message = getOrThrow(id);
        if (!admin && !message.getUserId().equals(operatorId)) {
            throw BusinessException.forbidden("只能删除自己的留言");
        }
        removeById(id);
    }

    private Message getOrThrow(Integer id) {
        Message message = getById(id);
        if (message == null) {
            throw BusinessException.notFound("留言不存在");
        }
        return message;
    }

    private PageResult<MessageVO> buildPage(IPage<Message> page) {
        PageResult<MessageVO> result = new PageResult<>();
        result.setRecords(assemble(page.getRecords()));
        result.setTotal(page.getTotal());
        result.setPageNum(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setPages(page.getPages());
        return result;
    }

    private List<MessageVO> assemble(List<Message> list) {
        if (list == null || list.isEmpty()) return new ArrayList<>();
        List<Integer> userIds = list.stream().map(Message::getUserId).distinct().collect(Collectors.toList());
        Map<Integer, String> usernames = new HashMap<>();
        if (!userIds.isEmpty()) {
            for (User u : userMapper.selectBatchIds(userIds)) {
                usernames.put(u.getId(), u.getUsername());
            }
        }
        List<MessageVO> out = new ArrayList<>(list.size());
        for (Message m : list) {
            MessageVO vo = MessageVO.from(m);
            vo.setUsername(usernames.get(m.getUserId()));
            out.add(vo);
        }
        return out;
    }
}
