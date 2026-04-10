package com.xinyirun.fs.filemanager.impl;

import com.xinyirun.fs.bean.entity.sys.app.SAppConfigEntity;
import com.xinyirun.fs.common.constant.SystemConstant;
import com.xinyirun.fs.common.utils.DateTimeUtil;
import com.xinyirun.fs.filemanager.config.StorageProperties;
import com.xinyirun.fs.filemanager.exception.StorageException;
import com.xinyirun.fs.filemanager.exception.StorageFileNotFoundException;
import com.xinyirun.fs.filemanager.interfaces.StorageSystem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

/**
 * @author zhangxh
 */
@Service
public class CommonStorageService implements StorageSystem, Serializable {

    private static final long serialVersionUID = -2255625348105758061L;

    @Autowired
    private LocalStorageService localStorageService;

    @Autowired
    private AliOssStorageService aliOssStorageService;

    @Autowired
    private StorageProperties storageProperties;

    @Override
    public String store(String fileUuid, MultipartFile multipartFile, String fileName, SAppConfigEntity sAppConfigEntity) {
        String rtn = "";
        switch (storageProperties.getSave_storage_type()) {
            case SystemConstant.STORAGE_TYPE.LOCAL_DISK:
                rtn = localStorageService.store(fileUuid, multipartFile, fileName, sAppConfigEntity);
                break;
            case SystemConstant.STORAGE_TYPE.ALI_OSS:
                rtn = aliOssStorageService.store(fileUuid, multipartFile, fileName, sAppConfigEntity);
                break;
            default:
                // 默认使用本地保存
                rtn = localStorageService.store(fileUuid, multipartFile, fileName, sAppConfigEntity);
                break;
        }
        return rtn;
    }

    @Override
    public String backupStore(String filePath, MultipartFile file) {
        String rtn = "";
        switch (storageProperties.getBackup_storage_type()) {
            case SystemConstant.STORAGE_TYPE.LOCAL_DISK:
                rtn = localStorageService.backupStore(filePath, file);
                break;
            case SystemConstant.STORAGE_TYPE.ALI_OSS:
                rtn = aliOssStorageService.backupStore(filePath, file);
                break;
            default:
                // 默认使用本地保存
                rtn = localStorageService.backupStore(filePath, file);
                break;
        }
        return rtn;
    }

    @Override
    public String fixStore(String filePath, MultipartFile file) {
        return null;
    }

    /**
     * 文件url
     * @return
     */
    public String getFileUrl(String filePath,String fileUuid, String fileName) {
        String rtn = "";
        switch (storageProperties.getSave_storage_type()) {
            case SystemConstant.STORAGE_TYPE.LOCAL_DISK:
                rtn = localStorageService.getFileUrl(filePath,fileUuid,fileName);
                break;
            case SystemConstant.STORAGE_TYPE.ALI_OSS:
                rtn = aliOssStorageService.getFileUrl(filePath,fileUuid,fileName);
                break;
            default:
                // 默认使用本地保存
                rtn = localStorageService.getFileUrl(filePath,fileUuid,fileName);
                break;
        }
        return rtn;
    }
}
