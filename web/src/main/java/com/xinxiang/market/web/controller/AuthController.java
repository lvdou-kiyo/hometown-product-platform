package com.xinxiang.market.web.controller;

import com.xinxiang.market.common.api.R;
import com.xinxiang.market.common.security.UserContext;
import com.xinxiang.market.domain.dto.LoginRequest;
import com.xinxiang.market.domain.dto.RegisterRequest;
import com.xinxiang.market.domain.vo.CaptchaVO;
import com.xinxiang.market.domain.vo.LoginVO;
import com.xinxiang.market.domain.vo.UserVO;
import com.xinxiang.market.service.AuthService;
import com.xinxiang.market.service.CaptchaService;
import com.xinxiang.market.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "01-认证")
public class AuthController {
    private final AuthService authService;
    private final CaptchaService captchaService;
    private final UserService userService;

    @GetMapping("/captcha")
    @Operation(summary = "获取图形验证码", description = "公开接口，返回 captchaId 和 base64 图片，登录时需要带上 captchaId")
    @SecurityRequirements
    public R<CaptchaVO> captcha() {
        return R.success(captchaService.generate());
    }

    @PostMapping("/login")
    @Operation(summary = "买家、商家或管理员登录", description = "公开接口，校验验证码、账号状态和 BCrypt 密码，成功后返回 JWT token")
    @SecurityRequirements
    public R<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return R.success(authService.login(request));
    }

    @PostMapping("/register")
    @Operation(summary = "注册买家账号", description = "公开接口，角色固定为 CUSTOMER")
    @SecurityRequirements
    public R<UserVO> register(@Valid @RequestBody RegisterRequest request) {
        return R.success(authService.register(request));
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前登录用户信息", description = "需要 token")
    public R<UserVO> me() {
        return R.success(userService.profile(UserContext.require().getId()));
    }
}
