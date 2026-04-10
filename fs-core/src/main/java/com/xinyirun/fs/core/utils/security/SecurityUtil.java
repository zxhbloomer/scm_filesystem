package com.xinyirun.fs.core.utils.security;

import com.xinyirun.fs.bean.bo.user.api.ApiUserBo;
import com.xinyirun.fs.bean.entity.master.user.MUserEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.xinyirun.fs.bean.bo.user.login.MUserBo;

/**
 * 安全类工具类
 * @author Administrator
 */
public class SecurityUtil {

    /**
     * 获取login的Authentication
     * @return
     */
    public static Authentication getAuthentication(){
        return SecurityContextHolder.getContext().getAuthentication();
    }


    /**
     * 获取 MUserEntity
     * @return
     */
    public static MUserEntity getLoginUserEntity(){
        return ((MUserBo) SecurityUtil.getAuthentication().getPrincipal()).getMUserEntity();
    }

    /**
     * 获取login的userid
     * @return
     */
    public static long getLoginUser_id(){
        if(SecurityUtil.getAuthentication() == null){
            return -1;
        } else {
            if(SecurityUtil.getAuthentication().getPrincipal() instanceof MUserBo){
                return ((MUserBo) SecurityUtil.getAuthentication().getPrincipal()).getMUserEntity().getId();
            } else if (SecurityUtil.getAuthentication().getPrincipal() instanceof ApiUserBo) {
                return -1;
            }
            return -1;
        }
    }

}