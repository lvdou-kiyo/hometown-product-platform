package com.xinxiang.market.service;

import com.xinxiang.market.common.api.ResultCode;
import com.xinxiang.market.common.exception.BusinessException;
import com.xinxiang.market.common.security.JwtTokenProvider;
import com.xinxiang.market.common.security.LoginUser;
import com.xinxiang.market.domain.dto.LoginRequest;
import com.xinxiang.market.domain.dto.RegisterRequest;
import com.xinxiang.market.domain.entity.UserEntity;
import com.xinxiang.market.domain.vo.LoginVO;
import com.xinxiang.market.domain.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserService userService;
    private final CaptchaService captchaService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public LoginVO login(LoginRequest request) {
        captchaService.validate(request.getCaptchaKey(), request.getCaptchaCode());
        UserEntity user = userService.findByUsername(request.getUsername().trim());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名或密码错误");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被停用");
        }
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getRole(), user.getRealName());
        return new LoginVO(jwtTokenProvider.createToken(loginUser),
                jwtTokenProvider.getExpirationSeconds(), userService.toVO(user));
    }

    @Transactional
    public UserVO register(RegisterRequest request) {
        return userService.toVO(userService.createCustomer(request));
    }
}
