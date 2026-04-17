package com.xinyirun.fs.security.token.open;

import com.xinyirun.fs.bean.vo.fs.STokenVo;
import com.xinyirun.fs.common.enums.ApiResultEnum;
import com.xinyirun.fs.common.exception.api.ApiBusinessException;
import com.xinyirun.fs.core.service.fs.ISTokenManageService;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

public class BearerTokenAuthenticationProvider implements AuthenticationProvider {

    private final ISTokenManageService tokenManageService;

    public BearerTokenAuthenticationProvider(ISTokenManageService tokenManageService) {
        this.tokenManageService = tokenManageService;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        BearerTokenAuthentication auth = (BearerTokenAuthentication) authentication;
        String secretKey = auth.getRawToken();
        String clientIp = getClientIp();

        STokenVo token;
        // Let ApiBusinessException propagate directly so the filter can return the correct error code.
        // Only wrap unexpected exceptions as BadCredentialsException.
        token = tokenManageService.validateAndConsume(secretKey, clientIp);

        if (token == null) {
            throw new BadCredentialsException(ApiResultEnum.TOKEN_INVALID.getMsg());
        }

        return new BearerTokenAuthentication(token, secretKey);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return BearerTokenAuthentication.class.isAssignableFrom(authentication);
    }

    private String getClientIp() {
        try {
            ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) return "unknown";
            HttpServletRequest request = attrs.getRequest();
            String ip = request.getHeader("X-Forwarded-For");
            if (ip != null && !ip.isBlank() && !"unknown".equalsIgnoreCase(ip)) {
                return ip.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        } catch (Exception e) {
            return "unknown";
        }
    }
}
