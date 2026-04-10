package com.xinyirun.fs.core.service.sys.app.token;

import com.xinyirun.fs.bean.bo.user.api.AppKeyAndSecretKeyBo;
import com.xinyirun.fs.bean.entity.sys.app.SAppConfigEntity;
import com.xinyirun.fs.core.service.base.v1.IBaseService;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zxh
 * @since 2019-07-04
 */
public interface ISTokenService extends IBaseService<SAppConfigEntity> {

    /**
     * api 权限入口
     * @param key_bo
     * @return
     */
    public UserDetails authenticateToken(AppKeyAndSecretKeyBo key_bo);

    /**
     * 根据登录的app_key,secret_key,查询是否存在
     *
     * @param app_key
     * @return
     */
    public SAppConfigEntity getDataByAppKey(String app_key);

    /**
     * 根据登录的app_key,secret_key,查询是否存在
     *
     * @param key_bo
     * @return
     */
    public SAppConfigEntity getDataByAppKeyAndSecretKey(AppKeyAndSecretKeyBo key_bo);
}
