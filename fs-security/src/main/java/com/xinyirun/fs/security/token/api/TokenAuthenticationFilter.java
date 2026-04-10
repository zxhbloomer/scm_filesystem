package com.xinyirun.fs.security.token.api;

import com.google.common.base.Strings;
import com.xinyirun.fs.bean.bo.user.api.AppKeyAndSecretKeyBo;
import com.xinyirun.fs.common.constant.SystemConstant;
import com.xinyirun.fs.common.enums.ApiResultEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;

/**
 * Grab the `?token=xxx` parameter into authentication, so as to trigger spring security's
 * authentication
 */

public class TokenAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain fc)
            throws ServletException, IOException {

        SecurityContext context = SecurityContextHolder.getContext();
        if (context.getAuthentication() != null && context.getAuthentication().isAuthenticated()) {
            // do nothing
        } else {
            String app_key;
            String secret_key;
            AppKeyAndSecretKeyBo key_bo = new AppKeyAndSecretKeyBo();
            Map<String, String[]> params = req.getParameterMap();
            if (!SystemConstant.REQUEST_METHOD_POST.equals(req.getMethod())) {
                req.setAttribute("error.msg", ApiResultEnum.SHOULD_BE_POST.getMsg());
                req.setAttribute("error.enum", ApiResultEnum.SHOULD_BE_POST);
                fc.doFilter(req, res);
                return;
            }
            if(params.isEmpty()){
                req.setAttribute("error.msg", ApiResultEnum.NEED_APP_KEY.getMsg());
                req.setAttribute("error.enum", ApiResultEnum.NEED_APP_KEY);
                fc.doFilter(req, res);
                return;
            }
            if (!params.containsKey("app_key")) {
                req.setAttribute("error.msg", ApiResultEnum.NEED_APP_KEY.getMsg());
                req.setAttribute("error.enum", ApiResultEnum.NEED_APP_KEY);
                fc.doFilter(req, res);
                return;
            }
            if (!params.containsKey("secret_key")) {
                req.setAttribute("error.msg", ApiResultEnum.NEED_SECRET_KEY.getMsg());
                req.setAttribute("error.enum", ApiResultEnum.NEED_SECRET_KEY);
                fc.doFilter(req, res);
                return;
            }
            if (params.containsKey("app_key")) {
                app_key = params.get("app_key")[0];
                if (!StringUtils.isEmpty(app_key)) {
                    key_bo.setApp_key(app_key);
                } else {
                    req.setAttribute("error.msg", ApiResultEnum.NOT_NULL_APP_KEY.getMsg());
                    req.setAttribute("error.enum", ApiResultEnum.NOT_NULL_APP_KEY);
                    fc.doFilter(req, res);
                    return;
                }
            }
            if (params.containsKey("secret_key")) {
                secret_key = params.get("secret_key")[0];
                if (!StringUtils.isEmpty(secret_key)) {
                    key_bo.setSecret_key(secret_key);
                } else {
                    req.setAttribute("error.msg", ApiResultEnum.NOT_NULL_SECRET_KEY.getMsg());
                    req.setAttribute("error.enum", ApiResultEnum.NOT_NULL_SECRET_KEY);
                    fc.doFilter(req, res);
                    return;
                }
            }

            Authentication auth = new TokenAuthentication(key_bo);
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        fc.doFilter(req, res);
    }

    class TokenAuthentication implements Authentication {

        private static final long serialVersionUID = -6833832100496230430L;

        private AppKeyAndSecretKeyBo key_bo;

        private TokenAuthentication(AppKeyAndSecretKeyBo key_bo) {
            this.key_bo = key_bo;
        }

        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            return null;
        }

        @Override
        public Object getCredentials() {
            return key_bo;
        }

        @Override
        public Object getDetails() {
            return null;
        }

        @Override
        public Object getPrincipal() {
            return null;
        }

        @Override
        public boolean isAuthenticated() {
            return false;
        }

        @Override
        public void setAuthenticated(boolean authenticated) throws IllegalArgumentException {
        }

        @Override
        public String getName() {
            return "token";
        }
    }
}
