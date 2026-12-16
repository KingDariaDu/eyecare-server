package com.dby.eyecareserver.vo;

import com.dby.eyecareserver.common.DateFormats;
import com.dby.eyecareserver.entity.Message;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** 留言视图 */
@Data
@Schema(description = "留言信息")
public class MessageVO {

    private Integer id;
    private Integer userId;
    private String username;
    private String content;
    private Integer status;
    private String statusText;
    private String reply;
    private String replyTime;
    private String createTime;

    public static MessageVO from(Message m) {
        if (m == null) return null;
        MessageVO vo = new MessageVO();
        vo.setId(m.getId());
        vo.setUserId(m.getUserId());
        vo.setContent(m.getContent());
        vo.setStatus(m.getStatus());
        vo.setStatusText(m.getStatus() != null && m.getStatus() == 1 ? "已回复" : "待回复");
        vo.setReply(m.getReply());
        vo.setReplyTime(DateFormats.dateTime(m.getReplyTime()));
        vo.setCreateTime(DateFormats.dateTime(m.getCreateTime()));
        return vo;
    }
}
