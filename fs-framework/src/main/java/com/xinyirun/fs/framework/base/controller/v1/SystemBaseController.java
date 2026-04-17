package com.xinyirun.fs.framework.base.controller.v1;

import com.xinyirun.fs.bean.bo.session.user.UserSessionBo;
import com.xinyirun.fs.bean.utils.servlet.ServletUtil;
import com.xinyirun.fs.common.constant.SystemConstant;
import com.xinyirun.fs.common.properies.FsConfigProperies;
import com.xinyirun.fs.common.utils.redis.RedisUtil;
import com.xinyirun.fs.common.utils.string.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * controller父类
 *
 * @author zhangxh
 */
@Slf4j
@Component
public class SystemBaseController {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private FsConfigProperies fsConfigProperies;

    @Autowired
    private RedisUtil redisUtil;

    /** 开发者模式，可以跳过验证码 */
    @Value("${fs.security.develop-model}")
    private Boolean developModel;

    /**
     * 获取当前登录用户的 session 数据
     */
    public UserSessionBo getUserSession() {
        return (UserSessionBo) ServletUtil.getUserSession();
    }

    /**
     * 判断是否正在上传文件
     */
    public Boolean isFileUploading() {
        String value = (String) redisUtil.get(SystemConstant.REDIS_LOCK.FILE_UPLOAD_KEY);
        if (StringUtil.isNotEmpty(value) && SystemConstant.REDIS_LOCK.WORKING.equals(value)) {
            return true;
        } else {
            return false;
        }
    }

}
