package com.xinyirun.fs.filemanager.config.alioss.template;

import com.aliyun.oss.OSS;
import com.aliyun.oss.common.utils.BinaryUtil;
import com.aliyun.oss.model.*;
import com.xinyirun.fs.filemanager.config.alioss.AliyunOssProperties;
import lombok.Getter;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static com.xinyirun.fs.filemanager.config.alioss.template.InnerUtils.checkArgument;

/**
 * 阿里云操作模版类, 简化常见操作
 */
@Getter
public class AliyunOssTemplate implements AliyunOssOptions {

    private final OSS ossClient;
    private final AliyunOssProperties ossProperties;

    public AliyunOssTemplate(OSS ossClient, AliyunOssProperties ossProperties) {
        this.ossClient = ossClient;
        this.ossProperties = ossProperties;
    }

    public PutObjectResult uploadFileStream(String path, InputStream stream) {
        return uploadFileStream(ossProperties.getBucket(), path, stream);
    }

    public PutObjectResult uploadFile(String path, File file) {
        return uploadFile(ossProperties.getBucket(), path, file);
    }

    public PutObjectResult uploadFileStream(String bucket, String pathKey, InputStream stream) {
        checkArgument(bucket != null && bucket.length() > 0, "bucket不能为空");
        checkArgument(pathKey != null && pathKey.length() > 0, "路径不能为空");
        checkArgument(stream != null, "文件不能为空");

        ObjectMetadata metadata = new ObjectMetadata();
        PutObjectResult result = ossClient.putObject(bucket, pathKey, stream, metadata);
        return result;
    }

    public PutObjectResult uploadFile(String bucket, String pathKey, File file) {
        checkArgument(bucket != null && bucket.length() > 0, "bucket不能为空");
        checkArgument(pathKey != null && pathKey.length() > 0, "路径不能为空");
        checkArgument(file != null, "文件不能为空");

        ObjectMetadata metadata = new ObjectMetadata();
        PutObjectResult result = ossClient.putObject(bucket, pathKey, file, metadata);
        return result;
    }


    /**
     * 文件上传
     * @param path
     * @param multipartFile
     * @return
     */
    @Override
    public PutObjectResult upload(String path, MultipartFile multipartFile) throws IOException {
        InputStream inputStream = multipartFile.getInputStream();
        return uploadFileStream(path, inputStream);
    }

    /**
     * 文件上传
     * @param path
     * @param file
     * @return
     */
    @Override
    public PutObjectResult upload(String path, File file) throws IOException {
        return uploadFile(path, file);
    }
}
