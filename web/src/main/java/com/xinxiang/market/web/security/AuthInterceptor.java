package com.xinxiang.market.web.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xinxiang.market.common.api.R;
import com.xinxiang.market.common.api.ResultCode;
import com.xinxiang.market.common.security.JwtTokenProvider;
import com.xinxiang.market.common.security.LoginUser;
import com.xinxiang.market.common.security.RequireRole;
import com.xinxiang.market.common.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {
    private static final Set<String> PUBLIC_GET_PATHS = new HashSet<>(Arrays.asList(
            "/api/products",
            "/api/categories"
    ));

    private final JwtTokenProvider jwtTokenProvider;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        String authorization = request.getHeader("Authorization");
        boolean hasToken = StringUtils.hasText(authorization) && authorization.startsWith("Bearer ");
        if (!hasToken) {
            if (isPublicGet(request)) {
                return true;
            }
            writeError(response, ResultCode.UNAUTHORIZED, "登录凭证缺失");
            return false;
        }
        try {
            LoginUser user = jwtTokenProvider.parseToken(authorization.substring(7).trim());
            UserContext.set(user);
            HandlerMethod method = (HandlerMethod) handler;
            RequireRole role = method.getMethodAnnotation(RequireRole.class);
            if (role == null) {
                role = method.getBeanType().getAnnotation(RequireRole.class);
            }
            if (role != null && Arrays.stream(role.value()).noneMatch(item -> item.equals(user.getRole()))) {
                writeError(response, ResultCode.FORBIDDEN, "当前角色无权执行该操作");
                return false;
            }
            return true;
        } catch (RuntimeException ex) {
            UserContext.clear();
            if (isPublicGet(request)) {
                return true;
            }
            writeError(response, ResultCode.UNAUTHORIZED, "登录已过期，请重新登录");
            return false;
        }
    }

    private boolean isPublicGet(HttpServletRequest request) {
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return false;
        }
        String path = request.getRequestURI();
        return PUBLIC_GET_PATHS.contains(path) || path.startsWith("/api/products/");
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }

    private void writeError(HttpServletResponse response, ResultCode code, String message) throws IOException {
        response.setStatus(code.getCode());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(R.fail(code, message)));
    }
}
