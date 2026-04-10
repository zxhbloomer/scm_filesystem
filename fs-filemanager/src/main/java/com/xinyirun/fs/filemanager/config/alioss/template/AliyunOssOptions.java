package com.xinyirun.fs.filemanager.config.alioss.template;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * 提供简化上传/下载的基本操作，复杂操作请使用原始客户端OSS.
 * <p>
 * 上传文件: uploadXxx 下载文件: downloadXxx
 */
public interface AliyunOssOptions {

    /**
     * 基本
     * @return
     */
    OSS getOssClient();


    /**
     * 文件上传
     * @param path
     * @param multipartFile
     * @return
     */
    PutObjectResult upload(String path, MultipartFile multipartFile) throws IOException;

    PutObjectResult upload(String path, File file) throws IOException;

}
