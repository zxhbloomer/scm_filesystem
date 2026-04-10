package com.xinyirun.fs.quartz.util;

import com.xinyirun.fs.bean.entity.quartz.SJobEntity;
import com.xinyirun.fs.bean.entity.quartz.SJobLogEntity;
import com.xinyirun.fs.bean.vo.quartz.SJobVo;
import com.xinyirun.fs.common.constant.ScheduleConstants;
import com.xinyirun.fs.common.utils.LocalDateTimeUtils;
import com.xinyirun.fs.common.utils.bean.BeanUtilsSupport;
import com.xinyirun.fs.common.utils.spring.SpringUtils;
import com.xinyirun.fs.quartz.service.ISJobLogQuartzService;
import com.xinyirun.fs.quartz.service.ISJobQuartzService;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.time.LocalDateTime;

/**
 * 抽象quartz调用
 *
 * @author
 */
@Slf4j
@DisallowConcurrentExecution
public abstract class AbstractQuartzJob implements Job {

    /**
     * 线程本地变量
     */
    private static ThreadLocal<LocalDateTime> threadLocal = new ThreadLocal<>();

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        SJobVo sysJob = new SJobVo();
        BeanUtilsSupport.copyProperties(context.getMergedJobDataMap().get(ScheduleConstants.TASK_PROPERTIES), sysJob);
        try {
            before(context, sysJob);
            // 获取最新的数据

            if (sysJob != null) {
                sysJob.setFire_time(LocalDateTimeUtils.convertDateToLDT(context.getFireTime()));
                sysJob.setScheduled_fire_time(LocalDateTimeUtils.convertDateToLDT(context.getScheduledFireTime()));
                sysJob.setPrev_fire_time(LocalDateTimeUtils.convertDateToLDT(context.getPreviousFireTime()));
                sysJob.setNext_fire_time(LocalDateTimeUtils.convertDateToLDT(context.getNextFireTime()));
                SJobEntity sJobEntity = new SJobEntity();
                BeanUtilsSupport.copyProperties(sysJob, sJobEntity);
                // 写入数据库当中
                SpringUtils.getBean(ISJobQuartzService.class).updateJob(sJobEntity);

                // 执行任务
                doExecute(context, sysJob);
            }
            after(context, sysJob, null);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("任务执行异常  - ：", e);
            after(context, sysJob, e);
        }
    }

    /**
     * 执行前
     *
     * @param context 工作执行上下文对象
     * @param sysJob  系统计划任务
     */
    protected void before(JobExecutionContext context, SJobVo sysJob) {
        threadLocal.set(LocalDateTime.now());
    }

    /**
     * 执行后，更新日志
     *
     */
    protected void after(JobExecutionContext context, SJobVo sysJob, Exception e) {
        LocalDateTime startTime = threadLocal.get();
        threadLocal.remove();

        SJobLogEntity sysJobLog = new SJobLogEntity();
        BeanUtilsSupport.copyProperties(sysJob, sysJobLog);
        sysJobLog.setJob_id(sysJob.getId());
        sysJobLog.setId(null);
        sysJobLog.setFire_time(LocalDateTimeUtils.convertDateToLDT(context.getFireTime()));
        sysJobLog.setScheduled_fire_time(LocalDateTimeUtils.convertDateToLDT(context.getScheduledFireTime()));
        sysJobLog.setPrev_fire_time(LocalDateTimeUtils.convertDateToLDT(context.getPreviousFireTime()));
        sysJobLog.setNext_fire_time(LocalDateTimeUtils.convertDateToLDT(context.getNextFireTime()));
        if(e != null) {
            // 执行出错
            sysJobLog.setMsg("NG：" + e.getMessage());
        } else {
            // 执行成功
            sysJobLog.setMsg("OK");
        }

        // 写入数据库当中
        SpringUtils.getBean(ISJobLogQuartzService.class).addJobLog(sysJobLog);
    }

    /**
     * 执行方法，由子类重载
     *
     * @param context 工作执行上下文对象
     * @param sysJob  系统计划任务
     * @throws Exception 执行过程中的异常
     */
    protected abstract void doExecute(JobExecutionContext context, SJobVo sysJob) throws Exception;
}
