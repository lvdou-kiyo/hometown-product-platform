package com.xinxiang.market.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_audit_log")
public class AuditLog extends BaseEntity {
    private Long userId;
    private String username;
    private String action;
    private String method;
    private String path;
    private String ip;
    private Integer success;
    private Long costMs;
}
