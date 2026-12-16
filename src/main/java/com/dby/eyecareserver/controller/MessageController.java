package com.dby.eyecareserver.controller;

import com.dby.eyecareserver.common.ApiResponse;
import com.dby.eyecareserver.common.PageQuery;
import com.dby.eyecareserver.common.PageResult;
import com.dby.eyecareserver.dto.MessageCreateRequest;
import com.dby.eyecareserver.dto.MessageReplyRequest;
import com.dby.eyecareserver.enums.Role;
import com.dby.eyecareserver.security.RequireRole;
import com.dby.eyecareserver.security.UserContext;
import com.dby.eyecareserver.service.MessageService;
import com.dby.eyecareserver.vo.MessageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 留言反馈接口。
 */
@Tag(name = "07-留言反馈")
@RestController
@RequestMapping("/api/v1/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @Operation(summary = "提交留言")
    @PostMapping
    public ApiResponse<MessageVO> create(@Valid @RequestBody MessageCreateRequest req) {
        return ApiResponse.ok("留言成功", messageService.create(UserContext.requireUserId(), req));
    }

    @Operation(summary = "我的留言（分页）")
    @GetMapping("/my")
    public ApiResponse<PageResult<MessageVO>> my(PageQuery query) {
        return ApiResponse.ok(messageService.pageMine(UserContext.requireUserId(), query));
    }

    @Operation(summary = "全部留言（管理员，分页，可按状态过滤 0待回复/1已回复）")
    @GetMapping
    @RequireRole(Role.ADMIN)
    public ApiResponse<PageResult<MessageVO>> all(PageQuery query, @RequestParam(required = false) Integer status) {
        return ApiResponse.ok(messageService.pageAll(query, status));
    }

    @Operation(summary = "回复留言（管理员）")
    @PostMapping("/{id}/reply")
    @RequireRole(Role.ADMIN)
    public ApiResponse<MessageVO> reply(@PathVariable Integer id, @Valid @RequestBody MessageReplyRequest req) {
        return ApiResponse.ok("回复成功", messageService.reply(id, req.getReply()));
    }

    @Operation(summary = "删除留言", description = "管理员可删任意，普通用户仅可删自己的")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Integer id) {
        messageService.delete(UserContext.requireUserId(), UserContext.isAdmin(), id);
        return ApiResponse.ok("删除成功", null);
    }
}
