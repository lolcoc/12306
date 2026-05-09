package com.example.infrastructure.aspect;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * @author lifei
 * @date 2026/3/17
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class PerformanceMonitorAspect {

    private final MeterRegistry meterRegistry;
    @Around("@annotation(org.springframework.web.bind.annotation.RequestMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.GetMapping)")
    public Object monitorPerformance(ProceedingJoinPoint pjp) throws Throwable {
        long startTime = System.currentTimeMillis();
        String methodName = pjp.getSignature().getName();
        String className = pjp.getTarget().getClass().getSimpleName();

        try {
            Object result = pjp.proceed();
            long costTime = System.currentTimeMillis() - startTime;

            meterRegistry.timer("api.response.time",
                            "method", className + "." + methodName)
                    .record(costTime, java.util.concurrent.TimeUnit.MILLISECONDS);

            if (costTime > 1000) {
                log.warn("[性能警告] {}.{} 执行缓慢，耗时：{}ms", className, methodName, costTime);
            } else if (costTime > 500) {
                log.info("[性能提示] {}.{} 执行完成，耗时：{}ms", className, methodName, costTime);
            } else {
                log.debug("[性能正常] {}.{} 执行完成，耗时：{}ms", className, methodName, costTime);
            }

            return result;

        } catch (Throwable e) {
            long costTime = System.currentTimeMillis() - startTime;
            log.error("[性能异常] {}.{} 执行失败，耗时：{}ms，错误：{}",
                    className, methodName, costTime, e.getMessage());

            meterRegistry.counter("api.error.total",
                            "method", className + "." + methodName,
                            "error", e.getClass().getSimpleName())
                    .increment();

            throw e;
        }
    }
}