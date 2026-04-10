package com.xinyirun.fs.bean.bo.session.user;

import com.xinyirun.fs.bean.config.base.v1.SessionBaseBean;
import com.xinyirun.fs.bean.entity.master.user.MUserEntity;
import com.xinyirun.fs.bean.bo.sys.SysInfoBo;
import com.xinyirun.fs.bean.bo.sys.app.SAppConfigBo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 用户的session数据
 * @ClassName: UserSessionBo
 * @Description:
 * @Author: zxh
 * @date: 2019/11/14
 * @Version: 1.0
 */
@Data
@Schema(name = "用户session", description = "用户session")
@EqualsAndHashCode(callSuper=false)
public class UserSessionBo extends SessionBaseBean implements Serializable {

    private static final long serialVersionUID = 4115465265205543377L;

    /**
     * 用户 信息
     */
    private MUserEntity user_info;

    /**
     * 系统参数
     */
    private SysInfoBo sys_Info;

    /**
     * app配置表
     */
    private SAppConfigBo appConfigBo;
}
