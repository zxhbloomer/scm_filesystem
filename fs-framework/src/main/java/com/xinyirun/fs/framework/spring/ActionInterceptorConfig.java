package com.xinyirun.fs.framework.spring;

import com.xinyirun.fs.framework.spring.interceptor.impl.ActionInterceptor;
import com.xinyirun.fs.framework.config.messageconverter.CallbackMappingJackson2HttpMessageConverter;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.method.support.HandlerMethodReturnValueHandler;
import org.springframework.web.servlet.config.annotation.*;

import java.nio.charset.Charset;
import java.util.List;

/**
 * @author zxh
 */
@Configuration
public class ActionInterceptorConfig implements WebMvcConfigurer {

    /**
     * 处理拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        String[] addPath = {"/**"};
        String[] excludePath = {"/getStudent", "/getUser"};
        registry.addInterceptor(new ActionInterceptor()).addPathPatterns(addPath).excludePathPatterns(excludePath);
    }

    /**
     * 静态资源处理 + SPA fallback
     * /s/** 等前端路由需要 fallback 到 index.html
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new org.springframework.web.servlet.resource.PathResourceResolver() {
                    @Override
                    protected org.springframework.core.io.Resource getResource(String resourcePath,
                            org.springframework.core.io.Resource location) throws java.io.IOException {
                        org.springframework.core.io.Resource resource = location.createRelative(resourcePath);
                        if (resource.exists() && resource.isReadable()) {
                            return resource;
                        }
                        // 有扩展名的请求（.js/.css/.png等）不做 fallback，让其正常 404
                        if (resourcePath.contains(".")) {
                            return null;
                        }
                        // SPA fallback: 前端路由（无扩展名）返回 index.html
                        return location.createRelative("index.html");
                    }
                });
    }

    @Override
    public void addReturnValueHandlers(List<HandlerMethodReturnValueHandler> returnValueHandlers) {
    }

    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        CallbackMappingJackson2HttpMessageConverter converter = new CallbackMappingJackson2HttpMessageConverter();
        converter.setDefaultCharset(Charset.forName("UTF-8"));
        converters.add(0, converter);
    }
}
