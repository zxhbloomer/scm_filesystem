package com.xinyirun.fs.filemanager.impl;

import com.aliyun.oss.model.PutObjectResult;
import com.xinyirun.fs.bean.entity.sys.app.SAppConfigEntity;
import com.xinyirun.fs.common.utils.DateTimeUtil;
import com.xinyirun.fs.filemanager.config.StorageProperties;
import com.xinyirun.fs.filemanager.config.alioss.template.AliyunOssTemplate;
import com.xinyirun.fs.filemanager.exception.StorageException;
import com.xinyirun.fs.filemanager.interfaces.StorageSystem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;

/**
 * @author zhangxh
 */
@Service
public class AliOssStorageService implements StorageSystem, Serializable {

    private static final long serialVersionUID = 8527181751887579713L;

    private  String strRootPath;

    @Autowired
    private StorageProperties storageProperties;

    @Autowired
    private AliyunOssTemplate aliyunOssTemplate;


    @Override
    public String store(String fileUuid, MultipartFile multipartFile, String fileName, SAppConfigEntity sAppConfigEntity) {
        this.strRootPath = sAppConfigEntity.getLocation();

        String filename = StringUtils.cleanPath(multipartFile.getOriginalFilename());

        try {
            if (multipartFile.isEmpty()) {
                throw new StorageException("空文件保存错误： " + filename);
            }
            if (filename.contains("..")) {
                // This is a security check
                throw new StorageException("保存的相对路径发生错误：" + filename);
            }

            // 获取路径
            String filePath = getServerAbsolutePath(strRootPath, fileUuid, fileName);
            PutObjectResult result = aliyunOssTemplate.upload(filePath,multipartFile);
            return filePath;
        } catch (IOException e) {
            throw new StorageException("保存文件发生错误：" + filename, e);
        }
    }

    @Override
    public String backupStore(String filePath, MultipartFile file) {
        try {
            PutObjectResult result = aliyunOssTemplate.upload(filePath,file);
            return filePath;
        } catch (IOException e) {
            throw new StorageException("保存文件发生错误：", e);
        }
    }

    @Override
    public String fixStore(String filePath, MultipartFile file) {
        try {
            PutObjectResult result = aliyunOssTemplate.upload(filePath,file);
            return filePath;
        } catch (IOException e) {
            throw new StorageException("保存文件发生错误：", e);
        }
    }

    /**
     * 获取保存路径
     */
    public String generateServerPath(String fileUuid, String fileName) {
        String separator = "/";

        if (fileUuid == null) {
            return null;
        }
        int modulus = getFileIdModulus(fileUuid);
        String today = DateTimeUtil.dateTime();
        String thisYear = DateTimeUtil.getYear();

        StringBuffer resumePath = new StringBuffer();
        resumePath.append(thisYear).append(separator).append(today).append(separator).append(modulus)
            .append(separator).append(fileUuid).append(separator).append(fileName);

        return resumePath.toString();
    }

    /**
     * 文件url
     * @return
     */
    public String getFileUrl(String filePath,String fileUuid, String fileName) {
        String _fileUrl = storageProperties.getFsName() + "/"
                + filePath.split("/")[filePath.split("/").length-1]
                +"/"
                + generateServerPath(fileUuid, fileName).replace(File.separator, "/");

        return _fileUrl;
    }

    /**
     *
     * @param fileId
     * @return
     */
    private int getFileIdModulus(String fileId) {
        int hashCode = fileId.hashCode();
        int modulus = Math.abs(hashCode % 1000);

        return modulus;
    }

    public String getServerAbsolutePath(String filePath,String fileUuid, String fileName) {
        String absoluteHostPath = filePath + "/" + generateServerPath(fileUuid, fileName);

        return absoluteHostPath;
    }
}
