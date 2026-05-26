package com.rikkeistore.aspect;

import com.rikkeistore.filter.RequestIdFilter;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class SystemMonitorAspect {
    private static final String ERROR_LOGGED_KEY = "errorLogged";

    @AfterThrowing(pointcut = "execution(* com.rikkeistore.service.*.*(..))", throwing = "exception")
    public void logServiceException(JoinPoint joinPoint, Exception exception) {
        if (MDC.get(ERROR_LOGGED_KEY) != null) {
            return;
        }

        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        String className = methodSignature.getDeclaringType().getSimpleName();
        String methodName = methodSignature.getName();
        String requestId = MDC.get(RequestIdFilter.REQUEST_ID_KEY);

        MDC.put(ERROR_LOGGED_KEY, Boolean.TRUE.toString());
        log.error("[{}] - [{}.{}] - Error: {}", requestId, className, methodName, exception.getMessage());
    }
}
