package com.xinxiang.market.domain.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class UserEntity extends BaseEntity {
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String role;
    private String status;
    private String avatar;

    @TableLogic
    private Integer deleted;
}
