package com.xinyirun.fs.security.config;


import com.xinyirun.fs.common.constant.SystemConstant;
import com.xinyirun.fs.core.service.fs.ISTokenManageService;
import com.xinyirun.fs.security.code.ValidateCodeGenerator;
import com.xinyirun.fs.security.code.img.ImageCodeGenerator;
import com.xinyirun.fs.security.code.sms.DefaultSmsSender;
import com.xinyirun.fs.security.code.sms.SmsCodeSender;
import com.xinyirun.fs.security.handler.FsAuthenticationAccessDeniedHandler;
import com.xinyirun.fs.security.handler.FsAuthenticationFailureHandler;
import com.xinyirun.fs.security.handler.FsAuthenticationSuccessHandler;
import com.xinyirun.fs.security.handler.FsLogoutHandler;
import com.xinyirun.fs.security.properties.FsSecurityProperties;
import com.xinyirun.fs.security.session.FsExpiredSessionStrategy;
import com.xinyirun.fs.security.session.FsInvalidSessionStrategy;
import com.xinyirun.fs.security.token.open.BearerTokenAuthenticationFilter;
import com.xinyirun.fs.security.token.open.BearerTokenAuthenticationProvider;
import com.xinyirun.fs.security.xss.XssFilter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.channel.ChannelProcessingFilter;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.session.InvalidSessionStrategy;
import com.xinyirun.fs.security.cors.CorsFilter;
import org.springframework.security.config.core.GrantedAuthorityDefaults;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true)
@EnableWebSecurity
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class FsSecurityConfig {

    @Autowired
    private FsAuthenticationFailureHandler fsAuthenticationFailureHandler;

    @Autowired
    private FsAuthenticationSuccessHandler fsAuthenticationSuccessHandler;

    @Autowired
    private FsSecurityProperties fsSecurityProperties;

    @Autowired
    private ISTokenManageService tokenManageService;

    @Autowired
    private com.xinyirun.fs.core.service.sys.user.FsUserDetailsService fsUserDetailsService;

    @Bean
    GrantedAuthorityDefaults grantedAuthorityDefaults() {
        return new GrantedAuthorityDefaults("");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    @Bean
    public LogoutHandler logoutHandler() {
        FsLogoutHandler fsLogoutHandler = new FsLogoutHandler();
        fsLogoutHandler.setSessionRegistry(sessionRegistry());
        return fsLogoutHandler;
    }

    @Bean
    public InvalidSessionStrategy invalidSessionStrategy() {
        FsInvalidSessionStrategy fsInvalidSessionStrategy = new FsInvalidSessionStrategy();
        fsInvalidSessionStrategy.setFsSecurityProperties(fsSecurityProperties);
        return fsInvalidSessionStrategy;
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return new FsAuthenticationAccessDeniedHandler();
    }

    @Bean
    @ConditionalOnMissingBean(name = "imageCodeGenerator")
    public ValidateCodeGenerator imageCodeGenerator() {
        ImageCodeGenerator imageCodeGenerator = new ImageCodeGenerator();
        imageCodeGenerator.setFsSecurityProperties(fsSecurityProperties);
        return imageCodeGenerator;
    }

    @Bean
    @ConditionalOnMissingBean(SmsCodeSender.class)
    public SmsCodeSender smsCodeSender() {
        return new DefaultSmsSender();
    }

    @Bean
    @SuppressWarnings({"unchecked", "rawtypes"})
    public FilterRegistrationBean xssFilterRegistrationBean() {
        FilterRegistrationBean filterRegistrationBean = new FilterRegistrationBean();
        filterRegistrationBean.setFilter(new XssFilter());
        filterRegistrationBean.setOrder(1);
        filterRegistrationBean.setEnabled(true);
        filterRegistrationBean.addUrlPatterns("/*");
        Map<String, String> initParameters = new HashMap<>();
        initParameters.put("excludes", "/favicon.ico,/img/*,/js/*,/css/*");
        initParameters.put("isIncludeRichText", "true");
        filterRegistrationBean.setInitParameters(initParameters);
        return filterRegistrationBean;
    }

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        String[] anonResourcesUrl = StringUtils.splitByWholeSeparatorPreserveAllTokens(
                fsSecurityProperties.getAnonResourcesUrl(), ",");
        return web -> web.ignoring().requestMatchers(anonResourcesUrl);
    }


    /**
     * 表单登录安全链（Order 1，匹配 /api/v1/**）
     */
    @Bean
    @Order(1)
    public SecurityFilterChain formLoginFilterChain(HttpSecurity http) throws Exception {
        String[] anonResourcesUrl = StringUtils.splitByWholeSeparatorPreserveAllTokens(
                fsSecurityProperties.getAnonResourcesUrl(), ",");

        http
            .securityMatcher("/api/v1/**")
            .exceptionHandling(ex -> ex.accessDeniedHandler(accessDeniedHandler()))
            .addFilterBefore(new CorsFilter(), ChannelProcessingFilter.class)
            .userDetailsService(fsUserDetailsService)
            .formLogin(form -> form
                .loginPage(fsSecurityProperties.getLoginUrl())
                .usernameParameter("username")
                .passwordParameter("password")
                .loginProcessingUrl(fsSecurityProperties.getCode().getImage().getLoginProcessingUrl())
                .successHandler(fsAuthenticationSuccessHandler)
                .failureHandler(fsAuthenticationFailureHandler)
            )
            .sessionManagement(session -> session
                .invalidSessionStrategy(invalidSessionStrategy())
                .maximumSessions(fsSecurityProperties.getMAX_SESSIONS())
                .expiredSessionStrategy(new FsExpiredSessionStrategy())
                .sessionRegistry(sessionRegistry())
            )
            .logout(logout -> logout
                .addLogoutHandler(logoutHandler())
                .deleteCookies("JSESSIONID")
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(anonResourcesUrl).permitAll()
                .requestMatchers(
                    fsSecurityProperties.getLoginUrl(),
                    SystemConstant.FEBS_REGIST_URL,
                    fsSecurityProperties.getCode().getImage().getCreateUrl(),
                    fsSecurityProperties.getCode().getSms().getCreateUrl(),
                    // 分享页公开接口（无需登录）
                    "/api/v1/fs/share/*/info",
                    "/api/v1/fs/share/verify/code",
                    "/api/v1/fs/share/*/items",
                    "/api/v1/fs/share/*/download/*",
                    // 预览接口凭 token 访问，无需登录
                    "/api/v1/fs/preview/*"
                ).permitAll()
                .anyRequest().authenticated()
            )
            .csrf(AbstractHttpConfigurer::disable);

        return http.build();
    }

    /**
     * 前端静态资源 + SPA 路由安全链（Order 2，全部放行）
     */
    /**
     * 对外开放 API 安全链（Order 2），匹配 /api/open/**，Bearer Token 认证
     */
    @Bean
    @Order(2)
    public SecurityFilterChain openApiFilterChain(HttpSecurity http) throws Exception {
        BearerTokenAuthenticationProvider bearerProvider =
            new BearerTokenAuthenticationProvider(tokenManageService);
        AuthenticationManager authManager = new ProviderManager(List.of(bearerProvider));

        http
            .securityMatcher("/api/open/**", "/api/service/**")
            .addFilterBefore(new CorsFilter(), ChannelProcessingFilter.class)
            .addFilterBefore(new BearerTokenAuthenticationFilter(authManager), BasicAuthenticationFilter.class)
            .authenticationManager(authManager)
            .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        return http.build();
    }

        @Bean
    @Order(3)
    public SecurityFilterChain staticResourceFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/", "/login", "/files/**", "/storage/**", "/transfer/**",
                    "/settings/**", "/profile/**", "/share/**", "/favorites/**",
                    "/token", "/token/**",
                    "/assets/**", "/favicon.ico", "/favicon.svg", "/logo.svg",
                    "/svg/**", "/css/**", "/js/**", "/fonts/**", "/img/**", "/index.html")
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }

}
