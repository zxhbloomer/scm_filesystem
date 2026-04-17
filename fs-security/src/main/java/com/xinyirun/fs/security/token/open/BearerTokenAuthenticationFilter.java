package com.xinyirun.fs.security.token.open;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xinyirun.fs.bean.result.utils.v1.ApiResultUtil;
import com.xinyirun.fs.common.enums.ApiResultEnum;
import com.xinyirun.fs.common.exception.api.ApiBusinessException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class BearerTokenAuthenticationFilter extends OncePerRequestFilter {

    private final AuthenticationManager authenticationManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public BearerTokenAuthenticationFilter(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String token = extractToken(request);
        if (!StringUtils.hasText(token)) {
            writeError(response, request, ApiResultEnum.TOKEN_MISSING);
            return;
        }

        try {
            BearerTokenAuthentication authRequest = new BearerTokenAuthentication(token);
            Authentication authResult = authenticationManager.authenticate(authRequest);
            SecurityContextHolder.getContext().setAuthentication(authResult);
        } catch (ApiBusinessException ex) {
            SecurityContextHolder.clearContext();
            writeErrorMsg(response, request, ex.getEnumData(), ex.getMessage());
            return;
        } catch (AuthenticationException ex) {
            SecurityContextHolder.clearContext();
            writeErrorMsg(response, request, ApiResultEnum.TOKEN_INVALID, ex.getMessage());
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7).trim();
        }
        return null;
    }

    private void writeError(HttpServletResponse response, HttpServletRequest request,
                            ApiResultEnum enumData) throws IOException {
        writeErrorMsg(response, request, enumData, enumData.getMsg());
    }

    private void writeErrorMsg(HttpServletResponse response, HttpServletRequest request,
                               ApiResultEnum enumData, String msg) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
            objectMapper.writeValueAsString(ApiResultUtil.NG(enumData, msg, request)));
        response.getWriter().flush();
    }
}
