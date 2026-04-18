package com.xinyirun.fs.api.controller.fs;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xinyirun.fs.bean.ao.filesystem.UploadFileResultAo;
import com.xinyirun.fs.bean.ao.result.ApiJsonResultAo;
import com.xinyirun.fs.bean.entity.fs.SDiskfileEntity;
import com.xinyirun.fs.bean.result.utils.v1.ApiResultUtil;
import com.xinyirun.fs.bean.vo.fs.SStorageSettingVo;
import com.xinyirun.fs.bean.vo.fs.STokenVo;
import com.xinyirun.fs.common.enums.ApiResultEnum;
import com.xinyirun.fs.core.service.fs.IFsUploadService;
import com.xinyirun.fs.core.service.fs.ISTokenManageService;
import com.xinyirun.fs.filemanager.impl.open.MinioStorageUploader;
import com.xinyirun.fs.security.token.open.BearerTokenAuthentication;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/service/v1")
@Slf4j
@Tag(name = "服务端上传接口（Bearer Token）")
public class FsServiceUploadController {

    @Autowired
    private ISTokenManageService tokenManageService;

    @Autowired
    private IFsUploadService uploadService;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${fs.storage.data-dir:${java.io.tmpdir}/fs-data}")
    private String storageDataDir;

    @Value("${fs.url.base-url:http://localhost:8089/fs/files}")
    private String fsBaseUrl;

    @Value("${fs.url.internal-base-url:http://localhost:8089/fs/files}")
    private String fsInternalUrl;

    @Operation(summary = "外部系统上传文件（Bearer Token 认证，兼容旧 /api/service/v1/upload 路径）")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiJsonResultAo<UploadFileResultAo>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "path", required = false, defaultValue = "") String path,
            HttpServletRequest request) {

        BearerTokenAuthentication auth =
            (BearerTokenAuthentication) SecurityContextHolder.getContext().getAuthentication();
        STokenVo token = (STokenVo) auth.getPrincipal();

        SStorageSettingVo storageSetting = tokenManageService.selectStorage(token);
        if (storageSetting == null) {
            return ResponseEntity.ok().body(
                ApiResultUtil.NG(ApiResultEnum.NO_AVAILABLE_STORAGE,
                    ApiResultEnum.NO_AVAILABLE_STORAGE.getMsg(), request));
        }

        String originalName = file.getOriginalFilename();
        String fileId = UUID.randomUUID().toString().replace("-", "");
        String suffix = "";
        if (originalName != null && originalName.contains(".")) {
            suffix = originalName.substring(originalName.lastIndexOf(".") + 1);
        }
        String storedFileName = originalName;
        String datePath = LocalDate.now().toString().replace("-", "/");
        String objectKey = datePath + "/" + fileId.substring(0, 8) + "/" + storedFileName;

        String platformIdentifier = storageSetting.getPlatform_identifier();
        String url;
        String internalUrl;

        // 1. 先上传到存储后端（失败则直接返回，DB 不写入）
        try {
            Map<String, Object> cfg = null;
            if (storageSetting.getConfig_data() != null && !storageSetting.getConfig_data().isEmpty()) {
                cfg = objectMapper.readValue(storageSetting.getConfig_data(),
                        new TypeReference<Map<String, Object>>() {});
            }

            if ("minio".equals(platformIdentifier)) {
                String endpoint   = (String) cfg.get("endpoint");
                String accessKey  = (String) cfg.get("accessKey");
                String secretKey  = (String) cfg.get("secretKey");
                String bucketName = (String) cfg.get("bucketName");
                MinioStorageUploader uploader = new MinioStorageUploader(endpoint, accessKey, secretKey, bucketName);
                try {
                    uploader.upload(file, objectKey);
                } finally {
                    uploader.close();
                }
                String publicEndpoint = (cfg.containsKey("publicEndpoint") && cfg.get("publicEndpoint") != null
                        && !cfg.get("publicEndpoint").toString().isEmpty())
                        ? cfg.get("publicEndpoint").toString() : endpoint;
                url         = publicEndpoint + "/" + bucketName + "/" + objectKey;
                internalUrl = endpoint + "/" + bucketName + "/" + objectKey;

            } else if ("aliyun_oss".equals(platformIdentifier)) {
                String endpoint     = (String) cfg.get("endpoint");
                String accessKey    = (String) cfg.get("accessKey");
                String secretKey    = (String) cfg.get("secretKey");
                String bucketName   = (String) cfg.get("bucketName");
                String customDomain = (String) cfg.get("customDomain");
                com.aliyun.oss.OSS ossClient = new com.aliyun.oss.OSSClientBuilder()
                        .build(endpoint, accessKey, secretKey);
                try {
                    ossClient.putObject(bucketName, objectKey, file.getInputStream());
                } finally {
                    ossClient.shutdown();
                }
                if (customDomain != null && !customDomain.isEmpty()) {
                    url = "https://" + customDomain + "/" + objectKey;
                } else {
                    url = "https://" + bucketName + "." + endpoint + "/" + objectKey;
                }
                internalUrl = url;

            } else {
                // local — objectKey 是相对路径 datePath/storedFileName
                Path storageDir = Paths.get(storageDataDir, datePath, fileId.substring(0, 8));
                Path finalFile  = storageDir.resolve(storedFileName);
                Files.createDirectories(storageDir);
                file.transferTo(finalFile.toFile());
                url         = fsBaseUrl + "/" + objectKey;
                internalUrl = fsInternalUrl + "/" + objectKey;
            }
        } catch (Exception e) {
            log.error("FsServiceUploadController: upload failed, platform={}", platformIdentifier, e);
            return ResponseEntity.ok().body(
                ApiResultUtil.NG(ApiResultEnum.UNKONW_ERROR, "文件上传失败: " + e.getMessage(), request));
        }

        // 2. 存储成功后写 DB
        SDiskfileEntity diskfile = new SDiskfileEntity();
        diskfile.setFileid(fileId);
        diskfile.setObject_key(objectKey);
        diskfile.setFile_name(originalName);
        diskfile.setDisplay_name(originalName);
        diskfile.setOriginal_name(originalName);
        diskfile.setFile_ext(suffix);
        diskfile.setFile_size(BigDecimal.valueOf(file.getSize()));
        diskfile.setUser_id(token.getOwner_user_id());
        diskfile.setStorage_platform_setting_id(storageSetting.getId());
        diskfile.setIs_dir(false);
        diskfile.setIs_deleted(false);
        diskfile.setUpload_date(LocalDateTime.now());
        uploadService.saveDiskfile(diskfile);

        // 3. 返回结果
        UploadFileResultAo result = new UploadFileResultAo();
        result.setFileUuid(fileId);
        result.setFileName(originalName);
        result.setFile_size(file.getSize());
        result.setUrl(url);
        result.setInternal_url(internalUrl);
        return ResponseEntity.ok().body(ApiResultUtil.OK(result));
    }
}
