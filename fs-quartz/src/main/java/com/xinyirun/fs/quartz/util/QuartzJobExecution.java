package com.xinyirun.fs.quartz.util;

import com.xinyirun.fs.bean.vo.quartz.SJobVo;
import org.quartz.JobExecutionContext;

/**
 * 定时任务处理（允许并发执行）
 * 
 * @author ruoyi
 *
 */
public class QuartzJobExecution extends AbstractQuartzJob {
    @Override
    protected void doExecute(JobExecutionContext context, SJobVo sysJob) throws Exception {
        JobInvokeUtil.invokeMethod(sysJob);
    }
}
