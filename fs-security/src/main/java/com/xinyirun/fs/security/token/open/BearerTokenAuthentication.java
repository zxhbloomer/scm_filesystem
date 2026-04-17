package com.xinyirun.fs.security.token.open;

import com.xinyirun.fs.bean.vo.fs.STokenVo;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import java.util.Collections;

public class BearerTokenAuthentication extends AbstractAuthenticationToken {

    private static final long serialVersionUID = 1L;

    private final String rawToken;
    private STokenVo principal;

    /** 未认证时使用（Filter 阶段） */
    public BearerTokenAuthentication(String rawToken) {
        super(Collections.emptyList());
        this.rawToken = rawToken;
        setAuthenticated(false);
    }

    /** 认证成功后使用（Provider 阶段） */
    public BearerTokenAuthentication(STokenVo principal, String rawToken) {
        super(Collections.emptyList());
        this.principal = principal;
        this.rawToken = rawToken;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() { return rawToken; }

    @Override
    public Object getPrincipal() { return principal; }

    public String getRawToken() { return rawToken; }
}
