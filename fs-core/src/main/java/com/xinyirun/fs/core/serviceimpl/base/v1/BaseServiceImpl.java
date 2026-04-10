package com.xinyirun.fs.core.serviceimpl.base.v1;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinyirun.fs.bean.bo.session.user.UserSessionBo;
import com.xinyirun.fs.bean.utils.servlet.ServletUtil;
import com.xinyirun.fs.core.service.base.v1.IBaseService;

/**
 * 扩展Mybatis-Plus接口
 *
 * @author
 */
public class BaseServiceImpl<M extends BaseMapper<T>, T> extends ServiceImpl<M, T> implements IBaseService<T> {

    /**
     * 获取当前登录用户的session数据
     * @return
     */
    public UserSessionBo getUserSession(){
        UserSessionBo bo = (UserSessionBo) ServletUtil.getUserSession();
        return bo;
    }

}
