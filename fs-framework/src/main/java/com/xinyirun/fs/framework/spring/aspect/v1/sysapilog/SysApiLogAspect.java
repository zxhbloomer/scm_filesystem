package com.xinyirun.fs.framework.spring.aspect.v1.sysapilog;

import com.alibaba.fastjson2.JSON;
import com.xinyirun.fs.bean.bo.log.sys.ApiLogBo;
import com.xinyirun.fs.bean.config.base.v1.BaseVo;
import com.xinyirun.fs.bean.entity.log.sys.SLogApiEntity;
import com.xinyirun.fs.common.annotations.SysApiLogAnnotion;
import com.xinyirun.fs.common.constant.SystemConstant;
import com.xinyirun.fs.common.properies.FsConfigProperies;
import com.xinyirun.fs.common.utils.ExceptionUtil;
import com.xinyirun.fs.common.utils.IPUtil;
import com.xinyirun.fs.core.service.log.sys.ISLogApiService;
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
public class SysApiLogAspect {

    @Autowired
    private FsConfigProperies fsConfigProperies;

    @Autowired
    private ISLogApiService iSLogApiService;

    @Pointcut("@annotation(com.xinyirun.fs.common.annotations.SysApiLogAnnotion)")
    public void sysApiLogAspect(){}

    /**
     * 环绕通知 @Around  ， 当然也可以使用 @Before (前置通知)  @After (后置通知)
     * @param point
     * @return
     * @throws Throwable
     */
    @Around("sysApiLogAspect()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();
        Object result = point.proceed();
        BigDecimal time =  new BigDecimal(System.currentTimeMillis() - beginTime);
        SLogApiEntity entity = new SLogApiEntity();
        try {
            ApiLogBo apiLogBo = printLog(point, time.longValue());
            if (fsConfigProperies.isLogSaveDb()){
                entity.setOperation(apiLogBo.getRemark());
                entity.setUrl(apiLogBo.getUrl());
                entity.setTime(apiLogBo.getExecTime());
                entity.setHttp_method(apiLogBo.getHttpMethod());
                entity.setClass_name(apiLogBo.getClassName());
                entity.setClass_method(apiLogBo.getClassMethod());
                entity.setIp(apiLogBo.getIp());
                entity.setParams(apiLogBo.getParams());
                entity.setC_time(apiLogBo.getCreateDate());
                entity.setType(SystemConstant.LOG_FLG.OK);
                // 获取session
                entity.setException(null);
            }
        } catch (Exception e) {
            entity.setException(e.getMessage());
            entity.setType(SystemConstant.LOG_FLG.NG);
            log.error("发生异常");
            log.error(e.getMessage());

        }
        iSLogApiService.save(entity);
        return result;
    }

    /**
     *  异常通知
     * @param joinPoint
     * @param e
     */
    @AfterThrowing(pointcut = "sysApiLogAspect()", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Throwable e) {
        // 获取request
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        SLogApiEntity entity = new SLogApiEntity();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        SysApiLogAnnotion apiLog = method.getAnnotation(SysApiLogAnnotion.class);
        if (fsConfigProperies.isLogSaveDb()){
            entity.setOperation(apiLog.value());
            entity.setUrl(request.getRequestURL().toString());
            entity.setTime(null);
            entity.setHttp_method(request.getMethod());
            entity.setClass_name(joinPoint.getTarget().getClass().getName());
            entity.setClass_method(((MethodSignature) joinPoint.getSignature()).getName());
            entity.setIp(IPUtil.getIpAdd());
            entity.setParams(convertArgsToJsonString(joinPoint.getArgs()));
            entity.setC_time(LocalDateTime.now());
            entity.setType(SystemConstant.LOG_FLG.NG);
            entity.setException(ExceptionUtil.getException(e));
        }
        iSLogApiService.save(entity);
    }

    /**
     * 打印日志
     * @param joinPoint
     * @param time
     */
    private ApiLogBo printLog(ProceedingJoinPoint joinPoint, Long time) {
        // 获取request
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        SysApiLogAnnotion apiLog = method.getAnnotation(SysApiLogAnnotion.class);
        ApiLogBo apiLogBo = ApiLogBo.builder()
            .className(joinPoint.getTarget().getClass().getName())
            .httpMethod(request.getMethod())
            .classMethod(((MethodSignature) joinPoint.getSignature()).getName())
            .params( convertArgsToJsonString(joinPoint.getArgs()))
            .execTime(time)
            .remark(apiLog.value())
            .createDate(LocalDateTime.now())
            .url(request.getRequestURL().toString())
            .ip(IPUtil.getIpAdd())
            .build();
        if(fsConfigProperies.isSysLog()){
            log.debug("======================日志开始================================");
            log.debug("日志名称         : " + apiLogBo.getRemark());
            log.debug("URL             : " + apiLogBo.getUrl());
            log.debug("HTTP方法         : " + apiLogBo.getHttpMethod());
            log.debug("IP               : " + apiLogBo.getIp());
            log.debug("类名             : " + apiLogBo.getClassName());
            log.debug("类方法           : " + apiLogBo.getClassMethod());
            log.debug("执行时间         : " + new BigDecimal(apiLogBo.getExecTime()).divide(BigDecimal.valueOf(1000)).toString() + "秒");
            log.debug("执行日期         : " + apiLogBo.getCreateDate());
            log.debug("参数             : " + apiLogBo.getParams());
            log.debug("======================日志结束================================");
        }
        return apiLogBo;
    }

    /**
     * 转换成json
     * @param args
     * @return
     */
    private String convertArgsToJsonString(Object[] args){
        if (args == null) {
            return null;
        }
        for (Object o : args) {
//            if(o instanceof BaseVo){
            String rtn = null;
            try {
                rtn = JSON.toJSONString(o);
            } catch (Exception e) {
                rtn=null;
            }

            if(o==null){
                rtn=null;
            }
            return rtn;
//            }
        }
        return null;
    }
}