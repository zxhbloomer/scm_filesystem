package com.xinyirun.fs.framework.spring;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * SPA 路由 fallback：所有非 API、非静态资源的路径都返回 index.html
 */
@Controller
public class SpaFallbackController {

    @RequestMapping(value = {"/", "/login", "/files", "/files/**", "/storage", "/storage/**",
            "/transfer", "/transfer/**", "/settings", "/settings/**", "/profile", "/profile/**",
            "/share", "/share/**", "/favorites", "/favorites/**",
            "/token", "/token/**"})
    @ResponseBody
    public org.springframework.http.ResponseEntity<byte[]> spa(HttpServletRequest request) throws IOException {
        Resource resource = new ClassPathResource("static/index.html");
        byte[] content = resource.getInputStream().readAllBytes();
        return org.springframework.http.ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(content);
    }
}
