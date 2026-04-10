package com.xinyirun.fs.security.session;

import com.xinyirun.fs.bean.result.utils.v1.ResponseResultUtil;
import com.xinyirun.fs.common.enums.ResultEnum;
import com.xinyirun.fs.common.exception.FsInvalidSessionStrategyException;
import com.xinyirun.fs.security.properties.FsSecurityProperties;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.session.InvalidSessionStrategy;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 处理 session 失效
 */
public class FsInvalidSessionStrategy implements InvalidSessionStrategy {

    private FsSecurityProperties securityProperties;

    private RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();

    private boolean createNewSession = true;

    @Override
    public void onInvalidSessionDetected(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // session过期后自动获取判断
        if (this.securityProperties.getCreateNewSession()) {
            request.getSession();
        }
        // if (CommonUtil.isAjaxRequest(request)) {

        ResponseResultUtil.responseWriteError(request,
            response,
            new FsInvalidSessionStrategyException("您的会话已过期，请重新登录！"),
            HttpStatus.UNAUTHORIZED.value(),
            ResultEnum.USER_SESSION_TIME_OUT_ERROR,
            "您的会话已过期，请重新登录！");

        // }
        // redirectStrategy.sendRedirect(request, response, fsSecurityProperties.getLogoutUrl());
    }

    public void setFsSecurityProperties(FsSecurityProperties securityProperties) {
        this.securityProperties = securityProperties;
    }
}
