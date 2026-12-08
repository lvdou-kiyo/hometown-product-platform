package com.xinxiang.market.common.security;

import java.io.Serializable;

public class LoginUser implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String role;
    private String realName;

    public LoginUser() {
    }

    public LoginUser(Long id, String username, String role, String realName) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.realName = realName;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public String getRealName() {
        return realName;
    }
}
