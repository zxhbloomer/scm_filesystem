package com.xinyirun.fs.framework.spring.aspect.v1.redislock;

import com.alibaba.fastjson2.JSON;
import com.xinyirun.fs.bean.bo.log.sys.SysLogBo;
import com.xinyirun.fs.bean.bo.session.user.UserSessionBo;
import com.xinyirun.fs.bean.config.base.v1.BaseVo;
import com.xinyirun.fs.bean.entity.log.sys.SLogApiEntity;
import com.xinyirun.fs.bean.entity.log.sys.SLogSysEntity;
import com.xinyirun.fs.bean.utils.servlet.ServletUtil;
import com.xinyirun.fs.common.annotations.SysApiLogAnnotion;
import com.xinyirun.fs.common.annotations.SysLogAnnotion;
import com.xinyirun.fs.common.constant.SystemConstant;
import com.xinyirun.fs.common.properies.FsConfigProperies;
import com.xinyirun.fs.common.utils.ExceptionUtil;
import com.xinyirun.fs.common.utils.IPUtil;
import com.xinyirun.fs.common.utils.redis.RedisUtil;
import com.xinyirun.fs.core.service.log.sys.ISLogService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author zxh
 */
@Aspect
@Component
@Slf4j
public class RedisLockAspect {

    @Autowired
    private RedisUtil redisUtil;

    @Pointcut("@annotation(com.xinyirun.fs.common.annotations.RedisFileUploadLockAnnotation)")
    public void redisLockAspect(){}

    /**
     * 环绕通知 @Around  ， 当然也可以使用 @Before (前置通知)  @After (后置通知)
     * @param point
     * @return
     * @throws Throwable
     */
    @Around("redisLockAspect()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();
        log.debug("--------------------------redis赋值working开始--------------------------");
        redisUtil.set(SystemConstant.REDIS_LOCK.FILE_UPLOAD_KEY, SystemConstant.REDIS_LOCK.WORKING);
        log.debug("--------------------------redis赋值working结束--------------------------");
        Object result = point.proceed();

        log.debug("--------------------------redis赋值done开始--------------------------");
        redisUtil.set(SystemConstant.REDIS_LOCK.FILE_UPLOAD_KEY, SystemConstant.REDIS_LOCK.DONE);
        log.debug("--------------------------redis赋值done开始--------------------------");
        return result;
    }

    /**
     *  异常通知
     * @param joinPoint
     * @param e
     */
    @AfterThrowing(pointcut = "redisLockAspect()", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Throwable e) {
        redisUtil.set(SystemConstant.REDIS_LOCK.FILE_UPLOAD_KEY, SystemConstant.REDIS_LOCK.DONE);
    }
}