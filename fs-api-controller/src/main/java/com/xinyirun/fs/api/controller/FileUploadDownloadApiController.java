package com.xinyirun.fs.api.controller;

import com.xinyirun.fs.bean.ao.filesystem.UploadFileResultAo;
import com.xinyirun.fs.bean.ao.result.ApiJsonResultAo;
import com.xinyirun.fs.bean.entity.sys.app.SAppConfigEntity;
import com.xinyirun.fs.bean.entity.sys.config.config.SConfigEntity;
import com.xinyirun.fs.bean.result.utils.v1.ApiResultUtil;
import com.xinyirun.fs.bean.vo.fs.SDiskfileVo;
import com.xinyirun.fs.common.annotations.RedisFileUploadLockAnnotation;
import com.xinyirun.fs.common.annotations.SysApiLogAnnotion;
import com.xinyirun.fs.common.constant.SystemConstant;
import com.xinyirun.fs.common.utils.UuidUtil;
import com.xinyirun.fs.core.service.fs.ISDiskfileService;
import com.xinyirun.fs.core.service.sys.app.token.ISTokenService;
import com.xinyirun.fs.core.service.sys.config.config.ISConfigService;
import com.xinyirun.fs.filemanager.impl.AliOssStorageService;
import com.xinyirun.fs.filemanager.impl.CommonStorageService;
import com.xinyirun.fs.framework.base.controller.v1.SystemBaseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * @author zhangxh
 */
@RestController
@RequestMapping(value = "/api/service/v1")
@Slf4j
@Tag(name = "文件上传")
public class FileUploadDownloadApiController  extends SystemBaseController {

    public static final String FS_DISK = "disk";

    @Autowired
    ISDiskfileService isDiskfileService;

    @Autowired
    private CommonStorageService storageService;


    @Autowired
    private AliOssStorageService aliOssStorageService;

    @Autowired
    ISTokenService iSTokenService;

    @Autowired
    private ISConfigService isConfigService;

    /**
     * 现阶段使用的方法
     * @param request
     * @param app_key
     * @return
     */
    @RedisFileUploadLockAnnotation()
    @SysApiLogAnnotion("文件上传接口")
    @Operation(summary = "用于外接Post上传请求，不重定向")
    @PostMapping("/upload")
    public ResponseEntity<ApiJsonResultAo<UploadFileResultAo>> upload(MultipartHttpServletRequest request, @RequestParam String app_key) {

        // 获取配置
        SAppConfigEntity sAppConfigEntity = iSTokenService.getDataByAppKey(app_key);

        Iterator<String> itr = request.getFileNames();
        // 只取一个文件，不取多个
        MultipartFile file = request.getFile(itr.next());
        String fileName = file.getOriginalFilename();
        final String finalFilename = fileName;
        String fileUuid = UuidUtil.randomUUID();
        Map<String,Object> map = doUpload(fileUuid, file, finalFilename, sAppConfigEntity);
        SDiskfileVo dbFile = isDiskfileService.dbSave(map, fileUuid, file, fileName, storageService.getFileUrl(sAppConfigEntity.getLocation(), fileUuid, fileName), sAppConfigEntity);

        String fsType = FS_DISK;

        UploadFileResultAo uploadFileResultAo = new UploadFileResultAo();
        uploadFileResultAo.setFileName(dbFile.getFile_name());
        uploadFileResultAo.setFile_size(dbFile.getFile_size().longValue());
        uploadFileResultAo.setFileUuid(dbFile.getFileid());
        uploadFileResultAo.setUrl(sAppConfigEntity.getBase_uri() + dbFile.getFile_url());
        uploadFileResultAo.setInternal_url(sAppConfigEntity.getInternal_uri() + dbFile.getFile_url());


        return ResponseEntity.ok().body(ApiResultUtil.OK(uploadFileResultAo));
    }

    /**
     * 现阶段使用的方法
     * @param request
     * @param app_key
     * @return
     */
    @RedisFileUploadLockAnnotation()
    @SysApiLogAnnotion("oss文件上传接口")
    @Operation(summary = "用于外接Post上传请求，不重定向")
    @PostMapping("/oss/upload")
    public ResponseEntity<ApiJsonResultAo<UploadFileResultAo>> ossupload(MultipartHttpServletRequest request, @RequestParam String app_key) {

        // 获取配置
        SAppConfigEntity sAppConfigEntity = iSTokenService.getDataByAppKey(app_key);

        Iterator<String> itr = request.getFileNames();
        // 只取一个文件，不取多个
        MultipartFile file = request.getFile(itr.next());
        String fileName = file.getOriginalFilename();
        final String finalFilename = fileName;
        String fileUuid = UuidUtil.randomUUID();
        Map<String,Object> map = doOssUpload(fileUuid, file, finalFilename, sAppConfigEntity);
        SDiskfileVo dbFile = isDiskfileService.dbSave(map, fileUuid, file, fileName, aliOssStorageService.getFileUrl(sAppConfigEntity.getLocation(), fileUuid, fileName), sAppConfigEntity);

        String fsType = FS_DISK;

        UploadFileResultAo uploadFileResultAo = new UploadFileResultAo();
        uploadFileResultAo.setFileName(dbFile.getFile_name());
        uploadFileResultAo.setFile_size(dbFile.getFile_size().longValue());
        uploadFileResultAo.setFileUuid(dbFile.getFileid());
        uploadFileResultAo.setUrl(sAppConfigEntity.getBase_uri() + dbFile.getFile_url());
        uploadFileResultAo.setInternal_url(sAppConfigEntity.getInternal_uri() + dbFile.getFile_url());


        return ResponseEntity.ok().body(ApiResultUtil.OK(uploadFileResultAo));
    }

    /**
     * 现阶段使用的方法
     * @param request
     * @param app_key
     * @return
     */
//    @SysApiLogAnnotion("文件上传接口")
//    @Operation(summary = "用于外接Post上传请求，不重定向")
//    @PostMapping("/apk/upload")
//    public ResponseEntity<ApiJsonResultAo<String>> uploadApk(MultipartHttpServletRequest request, @RequestParam String app_key) {
//
//        // 获取配置
//        SConfigEntity apkDir = isConfigService.getDataByKey(SystemConstant.APK_DIR);
//
//        // APK名称
//        SConfigEntity apkName = isConfigService.getDataByKey(SystemConstant.APK_NAME);
//
//        Iterator<String> itr = request.getFileNames();
//        // 只取一个文件，不取多个
//        MultipartFile file = request.getFile(itr.next());
//        String fileName = apkName.getValue() + SystemConstant.APK_LAST_NAME;
//
//        String filePath = apkDir.getValue() + File.separator + fileName;
//
//        File originFile = new File(filePath);
//
//        // 若存在,则重命名
//        if (originFile.exists()) {
//            String fn = originFile.getParent() + File.separator + apkName.getValue() + DateTimeUtil.dateTimeMillisNow() + SystemConstant.APK_LAST_NAME;
//            File newFile = new File(fn);
//            originFile.renameTo(newFile);
//        }
//
//        try {
//            if (file.isEmpty()) {
//                throw new StorageException("空文件保存错误： " + fileName);
//            }
//            FileUtils.writeByteArrayToFile(new File(filePath), file.getBytes());
//        } catch (IOException e) {
//            throw new StorageException("保存文件发生错误：" + fileName, e);
//        }
//
//
//        return ResponseEntity.ok().body(ApiResultUtil.OK("ok"));
//    }

    /**
     * 现阶段使用的方法
     * @param request
     * @param app_key
     * @return
     */
    @SysApiLogAnnotion("文件上传接口")
    @Operation(summary = "用于外接Post上传请求，不重定向")
    @PostMapping("/oss/apk/upload")
    public ResponseEntity<ApiJsonResultAo<String>> uploadOssApk(MultipartHttpServletRequest request, @RequestParam String app_key) {

        // 获取配置
        SAppConfigEntity sAppConfigEntity = iSTokenService.getDataByAppKey(app_key);

        // 获取配置
        SConfigEntity apkDir = isConfigService.getDataByKey(SystemConstant.APK_DIR_OSS);

        // APK名称
        SConfigEntity apkName = isConfigService.getDataByKey(SystemConstant.APK_NAME);

        Iterator<String> itr = request.getFileNames();
        // 只取一个文件，不取多个
        MultipartFile file = request.getFile(itr.next());
        String fileName = apkName.getValue() + SystemConstant.APK_LAST_NAME;

        String filePath = apkDir.getValue() + '/' + fileName;


        doApkUpload(filePath,file);

        String url = sAppConfigEntity.getAlioss_uri() + filePath;

        return ResponseEntity.ok().body(ApiResultUtil.OK(url));
    }

    /**
     * 文件上传
     * @param fileUuid
     * @param file
     * @param finalFilename
     * @param sAppConfigEntity
     * @return
     */
    public Map<String,Object> doUpload(String fileUuid, MultipartFile file, final String finalFilename, SAppConfigEntity sAppConfigEntity) {
        Map<String,Object> rtn = new HashMap<>();

        String filePath = storageService.store(fileUuid, file, finalFilename, sAppConfigEntity);
        rtn.put("local",filePath);

        return rtn;
    }

    /**
     * 文件上传
     * @param fileUuid
     * @param file
     * @param finalFilename
     * @param sAppConfigEntity
     * @return
     */
    public Map<String,Object> doOssUpload(String fileUuid, MultipartFile file, final String finalFilename, SAppConfigEntity sAppConfigEntity) {
        Map<String,Object> rtn = new HashMap<>();

        String filePath = aliOssStorageService.store(fileUuid, file, finalFilename, sAppConfigEntity);
        rtn.put("local",filePath);

        return rtn;
    }

    /**
     * apk文件上传
     * @param filePath
     * @param file
     * @return
     */
    public Map<String,Object> doApkUpload(String filePath, MultipartFile file) {
        Map<String,Object> rtn = new HashMap<>();

        String path = aliOssStorageService.fixStore(filePath, file);
        rtn.put("local",path);

        return rtn;
    }

}
