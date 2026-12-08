package com.xinxiang.market.web.aspect;

import com.xinxiang.market.common.security.LoginUser;
import com.xinxiang.market.common.security.UserContext;
import com.xinxiang.market.domain.entity.AuditLog;
import com.xinxiang.market.mapper.AuditLogMapper;
import com.xinxiang.market.web.annotation.Audit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {
    private final AuditLogMapper auditLogMapper;

    @Around("@annotation(audit)")
    public Object record(ProceedingJoinPoint point, Audit audit) throws Throwable {
        long start = System.currentTimeMillis();
        boolean success = true;
        try {
            return point.proceed();
        } catch (Throwable ex) {
            success = false;
            throw ex;
        } finally {
            try {
                saveLog(audit.value(), success, System.currentTimeMillis() - start);
            } catch (RuntimeException ex) {
                log.warn("Failed to persist audit log", ex);
            }
        }
    }

    private void saveLog(String action, boolean success, long costMs) {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }
        HttpServletRequest request = attributes.getRequest();
        LoginUser user = UserContext.get();
        AuditLog logEntry = new AuditLog();
        if (user != null) {
            logEntry.setUserId(user.getId());
            logEntry.setUsername(user.getUsername());
        }
        logEntry.setAction(action);
        logEntry.setMethod(request.getMethod());
        logEntry.setPath(request.getRequestURI());
        logEntry.setIp(clientIp(request));
        logEntry.setSuccess(success ? 1 : 0);
        logEntry.setCostMs(costMs);
        auditLogMapper.insert(logEntry);
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.trim().isEmpty()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
