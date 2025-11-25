package com.jky.coindesk.aop;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void controller() {
    }

    @Before("controller()")
    public void logBefore(JoinPoint joinPoint) {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            logger.info("==> Request: {} {} from {}", request.getMethod(), request.getRequestURI(), request.getRemoteAddr());
            if (joinPoint.getArgs().length > 0) {
                logger.info("    Request Body: {}", objectMapper.writeValueAsString(joinPoint.getArgs()));
            }
        } catch (JsonProcessingException e) {
            logger.error("Error logging request body", e);
        } catch (Exception e) {
            logger.error("Error in AOP Before advice", e);
        }
    }

    @AfterReturning(pointcut = "controller()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            logger.info("<== Response for {} {}: {}", request.getMethod(), request.getRequestURI(), objectMapper.writeValueAsString(result));
        } catch (JsonProcessingException e) {
            logger.error("Error logging response body", e);
        } catch (Exception e) {
            logger.error("Error in AOP AfterReturning advice", e);
        }
    }

    @AfterThrowing(pointcut = "controller()", throwing = "e")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable e) {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        logger.error("<== Exception in {} {}: {}", request.getMethod(), request.getRequestURI(), e.getMessage());
    }
}
