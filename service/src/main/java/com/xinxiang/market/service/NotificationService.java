package com.xinxiang.market.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.xinxiang.market.common.api.PageResult;
import com.xinxiang.market.common.api.ResultCode;
import com.xinxiang.market.common.exception.BusinessException;
import com.xinxiang.market.domain.entity.Notification;
import com.xinxiang.market.domain.vo.NotificationVO;
import com.xinxiang.market.mapper.NotificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationMapper notificationMapper;

    public void send(Long userId, String title, String content, String type, Long relatedId) {
        if (userId == null) {
            return;
        }
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setReadFlag(0);
        notification.setRelatedId(relatedId);
        notificationMapper.insert(notification);
    }

    public PageResult<NotificationVO> page(Long userId, int page, int size) {
        PageHelper.startPage(page, size);
        List<Notification> items = notificationMapper.selectList(
                new LambdaQueryWrapper<Notification>()
                        .eq(Notification::getUserId, userId)
                        .orderByAsc(Notification::getReadFlag)
                        .orderByDesc(Notification::getCreatedAt)
        );
        PageInfo<Notification> pageInfo = new PageInfo<>(items);
        List<NotificationVO> records = items.stream().map(this::toVO).collect(Collectors.toList());
        return new PageResult<>(records, pageInfo.getTotal(), page, size);
    }

    public long unreadCount(Long userId) {
        return notificationMapper.selectCount(
                new LambdaQueryWrapper<Notification>()
                        .eq(Notification::getUserId, userId)
                        .eq(Notification::getReadFlag, 0)
        );
    }

    public void markRead(Long id, Long userId) {
        int affected = notificationMapper.update(null,
                new LambdaUpdateWrapper<Notification>()
                        .eq(Notification::getId, id)
                        .eq(Notification::getUserId, userId)
                        .set(Notification::getReadFlag, 1)
        );
        if (affected == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "通知不存在");
        }
    }

    public void markAllRead(Long userId) {
        notificationMapper.update(null,
                new LambdaUpdateWrapper<Notification>()
                        .eq(Notification::getUserId, userId)
                        .eq(Notification::getReadFlag, 0)
                        .set(Notification::getReadFlag, 1)
        );
    }

    private NotificationVO toVO(Notification item) {
        NotificationVO vo = new NotificationVO();
        vo.setId(item.getId());
        vo.setTitle(item.getTitle());
        vo.setContent(item.getContent());
        vo.setType(item.getType());
        vo.setRead(item.getReadFlag() != null && item.getReadFlag() == 1);
        vo.setRelatedId(item.getRelatedId());
        vo.setCreatedAt(item.getCreatedAt());
        return vo;
    }
}
