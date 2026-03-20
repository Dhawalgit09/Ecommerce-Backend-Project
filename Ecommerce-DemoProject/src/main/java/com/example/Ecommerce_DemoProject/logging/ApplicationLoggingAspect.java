package com.example.Ecommerce_DemoProject.logging;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ApplicationLoggingAspect {

    @Around(
            "within(com.example.Ecommerce_DemoProject.controller..*) || " +
            "within(com.example.Ecommerce_DemoProject.service..*) || " +
            "within(com.example.Ecommerce_DemoProject.bootstrap..*)"
    )
    public Object logExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        Logger logger = LoggerFactory.getLogger(joinPoint.getTarget().getClass());

        if (!logger.isDebugEnabled()) {
            return joinPoint.proceed();
        }

        long startTime = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().toShortString();
        logger.debug("Entering {}", methodName);

        try {
            Object result = joinPoint.proceed();
            long durationMs = System.currentTimeMillis() - startTime;
            logger.debug("Completed {} in {} ms", methodName, durationMs);
            return result;
        } catch (Throwable ex) {
            long durationMs = System.currentTimeMillis() - startTime;
            logger.debug(
                    "Failed {} in {} ms with {}",
                    methodName,
                    durationMs,
                    ex.getClass().getSimpleName()
            );
            throw ex;
        }
    }
}
