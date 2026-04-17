package com.xinyirun.fs.api.controller.fs;

import com.xinyirun.fs.bean.ao.result.ApiJsonResultAo;
import com.xinyirun.fs.bean.result.utils.v1.ApiResultUtil;
import com.xinyirun.fs.bean.vo.fs.SDiskfileVo;
import com.xinyirun.fs.common.utils.redis.RedisUtil;
import com.xinyirun.fs.core.service.fs.ISDiskfileService;
import com.xinyirun.fs.framework.base.controller.v1.SystemBaseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * 文件预览 Controller
 * - POST /api/v1/fs/preview/token/{fileId}  生成短时预览 token（需登录）
 * - GET  /api/v1/fs/preview/{fileId}         凭 token 获取文件流（无需登录）
 */
@RestController
@RequestMapping("/api/v1/fs/preview")
@Slf4j
@Tag(name = "文件预览")
public class FsPreviewController extends SystemBaseController {

    private static final String REDIS_KEY_PREFIX = "fs:preview:token:";
    private static final long TOKEN_EXPIRE_SECONDS = 300L; // 5 分钟

    @Autowired
    private ISDiskfileService diskfileService;

    @Autowired
    private RedisUtil redisUtil;

    @Operation(summary = "生成文件预览 token（需登录）")
    @PostMapping("/token/{fileId}")
    public ResponseEntity<ApiJsonResultAo<String>> previewToken(@PathVariable String fileId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        redisUtil.set(REDIS_KEY_PREFIX + token, fileId, TOKEN_EXPIRE_SECONDS);
        return ResponseEntity.ok().body(ApiResultUtil.OK(token));
    }

    @Operation(summary = "凭 token 预览文件（无需登录，inline 返回文件流）")
    @GetMapping("/{fileId}")
    public ResponseEntity<?> previewFile(
            @PathVariable String fileId,
            @RequestParam(required = false) String previewToken) throws IOException {

        // 校验 token
        if (previewToken == null || previewToken.isBlank()) {
            return ResponseEntity.status(401).body("缺少预览 token");
        }
        Object cached = redisUtil.get(REDIS_KEY_PREFIX + previewToken);
        if (cached == null || !fileId.equals(cached.toString())) {
            return ResponseEntity.status(401).body("预览链接已失效，请重新打开");
        }

        SDiskfileVo diskfile = diskfileService.selectByFileid(fileId);
        if (diskfile == null || diskfile.getObject_key() == null) {
            return ResponseEntity.notFound().build();
        }
        File file = new File(diskfile.getObject_key());
        if (!file.exists() || !file.isFile()) {
            return ResponseEntity.notFound().build();
        }

        String mimeType = diskfile.getMime_type();
        MediaType mediaType;
        try {
            mediaType = mimeType != null ? MediaType.parseMediaType(mimeType) : MediaType.APPLICATION_OCTET_STREAM;
        } catch (Exception e) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        String displayName = diskfile.getDisplay_name() != null ? diskfile.getDisplay_name() : file.getName();
        String encodedName = URLEncoder.encode(displayName, StandardCharsets.UTF_8).replace("+", "%20");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename*=UTF-8''" + encodedName)
                .contentType(mediaType)
                .contentLength(file.length())
                .body(new InputStreamResource(new FileInputStream(file)));
    }
}
