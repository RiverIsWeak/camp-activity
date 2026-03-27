package com.melot.kk.activity.camp.server.config;

import com.melot.kk.result.constants.CommonCode;
import com.melot.kk.result.domain.Result;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * AopConfig.
 *
 * @author junjian.lan@melot.cn
 * description:
 * path:com.melot.kk.activity.cupid.server.config-AopConfig
 * date: 2021/1/22 11:12
 * version: 1.0.0
 */
@EnableAspectJAutoProxy
@Aspect
@Slf4j
@Configuration
public class AopConfig {
    @Around("execution(public * com.melot.kk.activity.camp.server.impl.*.*(..))")
    public Object doAround(ProceedingJoinPoint pjp) throws Throwable {
        Object result;
        try {
            result = pjp.proceed();
        } catch (Exception e) {
            log.error("doAroundError ex:", e);
            return Result.error(CommonCode.SERVER_ERROR);
        }
        return result;
    }
}
