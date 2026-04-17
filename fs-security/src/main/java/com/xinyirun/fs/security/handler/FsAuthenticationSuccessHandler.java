package com.xinyirun.fs.security.handler;

import com.xinyirun.fs.bean.bo.session.user.UserSessionBo;
import com.xinyirun.fs.bean.entity.master.user.MUserEntity;
import com.xinyirun.fs.bean.result.utils.v1.ResponseResultUtil;
import com.xinyirun.fs.bean.utils.servlet.ServletUtil;
import com.xinyirun.fs.common.constant.SystemConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 登录成功处理器：构建 UserSessionBo 存入 Session，返回 JSON 响应
 */
@Slf4j
@Component
public class FsAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    // 使用 ApplicationContext 延迟获取，避免循环依赖
    @Autowired
    private org.springframework.context.ApplicationContext applicationContext;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        response.setContentType(SystemConstant.JSON_UTF8);
        try {
            // 1. 获取登录用户名
            String username = ((User) authentication.getPrincipal()).getUsername();

            // 2. 查询用户信息
            com.xinyirun.fs.core.mapper.master.user.MUserMapper userMapper =
                    applicationContext.getBean(com.xinyirun.fs.core.mapper.master.user.MUserMapper.class);
            MUserEntity userEntity = userMapper.getDataByName(username);

            // 3. 构建 UserSessionBo 存入 Session
            UserSessionBo userSessionBo = new UserSessionBo();
            userSessionBo.setUser_info(userEntity);

            HttpSession session = request.getSession();
            String sessionId = session.getId();
            String key = SystemConstant.SESSION_PREFIX.SESSION_USER_PREFIX_PREFIX + "_" + sessionId;
            session.setAttribute(key, userSessionBo);

            // 4. 返回成功响应（含 sessionId，前端可忽略，Session Cookie 自动管理）
            Map<String, String> data = new HashMap<>();
            data.put("sessionId", sessionId);
            ResponseResultUtil.responseWriteOK(data, response);

        } catch (Exception e) {
            log.error("登录成功处理失败", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"success\":false,\"message\":\"登录处理失败，请联系管理员\"}");
        }
    }
}
