package com.xinyirun.fs.filemanager.interfaces;

import com.xinyirun.fs.bean.entity.sys.app.SAppConfigEntity;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.stream.Stream;

public interface StorageSystem {

    /**
     * 文件上传保存
     * @param uuid
     * @param file
     * @param fileName
     * @param sAppConfigEntity
     * @return
     */
    String store(String uuid, MultipartFile file, String fileName, SAppConfigEntity sAppConfigEntity);


    /**
     * 文件备份保存
     * @param uuid
     * @param file
     * @param fileName
     * @param sAppConfigEntity
     * @return
     */
    String backupStore(String filePath, MultipartFile file);

    /**
     * 文件备份保存
     * @param uuid
     * @param file
     * @param fileName
     * @param sAppConfigEntity
     * @return
     */
    String fixStore(String filePath, MultipartFile file);

}
