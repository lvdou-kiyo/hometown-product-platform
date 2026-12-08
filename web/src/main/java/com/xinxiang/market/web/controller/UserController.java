package com.xinxiang.market.web.controller;

import com.xinxiang.market.common.api.R;
import com.xinxiang.market.common.security.UserContext;
import com.xinxiang.market.domain.dto.ProfileRequest;
import com.xinxiang.market.domain.vo.UserVO;
import com.xinxiang.market.service.UserService;
import com.xinxiang.market.web.annotation.Audit;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "09-个人中心")
public class UserController {
    private final UserService userService;

    @GetMapping("/profile")
    @Operation(summary = "查询个人资料", description = "三类角色都能调用，返回自己的账号信息")
    public R<UserVO> profile() {
        return R.success(userService.profile(UserContext.require().getId()));
    }

    @PutMapping("/profile")
    @Audit("UPDATE_PROFILE")
    @Operation(summary = "修改个人资料", description = "可改昵称、手机号、头像，会写审计日志")
    public R<UserVO> update(@Valid @RequestBody ProfileRequest request) {
        return R.success(userService.updateProfile(UserContext.require().getId(), request));
    }
}
