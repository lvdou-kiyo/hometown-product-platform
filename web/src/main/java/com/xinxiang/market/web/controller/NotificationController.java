package com.xinxiang.market.web.controller;

import com.xinxiang.market.common.api.PageResult;
import com.xinxiang.market.common.api.R;
import com.xinxiang.market.common.security.UserContext;
import com.xinxiang.market.domain.vo.NotificationVO;
import com.xinxiang.market.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "10-站内通知")
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping
    @Operation(summary = "分页查询我的站内通知", description = "下单、支付、发货、审核等节点会自动发通知")
    public R<PageResult<NotificationVO>> page(@RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        return R.success(notificationService.page(UserContext.require().getId(), page, size));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "查询未读通知数量", description = "前端顶部红点用这个接口")
    public R<Map<String, Long>> unread() {
        return R.success(Collections.singletonMap("count",
                notificationService.unreadCount(UserContext.require().getId())));
    }

    @PutMapping("/{id}/read")
    @Operation(summary = "标记单条通知为已读", description = "只能标记自己的通知")
    public R<Void> read(@PathVariable Long id) {
        notificationService.markRead(id, UserContext.require().getId());
        return R.success();
    }

    @PutMapping("/read-all")
    @Operation(summary = "全部标记为已读", description = "清空当前用户的未读数")
    public R<Void> readAll() {
        notificationService.markAllRead(UserContext.require().getId());
        return R.success();
    }
}
