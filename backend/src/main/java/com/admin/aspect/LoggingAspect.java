package com.admin.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.UUID;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LoggingAspect {

    private final ObjectMapper objectMapper;

    @Pointcut("execution(* com.admin.controller.*.*(..))")
    public void controllerPointcut() {}

    @Pointcut("execution(* com.admin.service.*.*(..))")
    public void servicePointcut() {}

    @Around("controllerPointcut()")
    public Object logControllerAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();
        
        // 获取请求信息
        HttpServletRequest request = getRequest();
        String httpMethod = request != null ? request.getMethod() : "UNKNOWN";
        String uri = request != null ? request.getRequestURI() : "UNKNOWN";
        String clientIp = request != null ? getClientIp(request) : "UNKNOWN";
        
        // 记录请求日志
        log.info("[{}] ==> {} {} | IP: {} | {}.{}()", 
                requestId, httpMethod, uri, clientIp, className, methodName);
        
        // 记录请求参数（排除敏感信息）
        Object[] args = joinPoint.getArgs();
        if (args != null && args.length > 0) {
            try {
                String params = sanitizeParams(args);
                log.debug("[{}] 请求参数: {}", requestId, params);
            } catch (Exception e) {
                log.debug("[{}] 请求参数: {}", requestId, Arrays.toString(args));
            }
        }
        
        long startTime = System.currentTimeMillis();
        Object result = null;
        try {
            result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            
            // 记录响应日志
            log.info("[{}] <== {} {} | 耗时: {}ms | 状态: SUCCESS", 
                    requestId, httpMethod, uri, duration);
            
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("[{}] <== {} {} | 耗时: {}ms | 状态: ERROR | 异常: {}", 
                    requestId, httpMethod, uri, duration, e.getMessage());
            throw e;
        }
    }

    @Around("servicePointcut()")
    public Object logServiceAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();
        
        log.debug("Service调用: {}.{}()", className, methodName);
        
        long startTime = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            log.debug("Service完成: {}.{}() | 耗时: {}ms", className, methodName, duration);
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.warn("Service异常: {}.{}() | 耗时: {}ms | 异常: {}", 
                    className, methodName, duration, e.getMessage());
            throw e;
        }
    }

    private HttpServletRequest getRequest() {
        try {
            ServletRequestAttributes attributes = 
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attributes != null ? attributes.getRequest() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private String sanitizeParams(Object[] args) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < args.length; i++) {
            if (i > 0) sb.append(", ");
            Object arg = args[i];
            if (arg == null) {
                sb.append("null");
            } else {
                String argStr = arg.toString();
                // 隐藏密码等敏感信息
                if (argStr.toLowerCase().contains("password")) {
                    sb.append("[PROTECTED]");
                } else if (argStr.length() > 200) {
                    sb.append(argStr.substring(0, 200)).append("...");
                } else {
                    sb.append(argStr);
                }
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
