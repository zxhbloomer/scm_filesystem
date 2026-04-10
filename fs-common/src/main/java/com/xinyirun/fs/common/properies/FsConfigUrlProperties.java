package com.xinyirun.fs.common.properies;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author zxh
 */
@Component
@ConfigurationProperties(prefix = "fs.url")
public class FsConfigUrlProperties {

    /**
     * 临时目录
     */
    private String tempDir;

    /**
     * 临时目录uri
     */
    private String tempUri;

    /**
     * APK 存放目录
     */
    private String apkDir;

    /**
     * 文件上传目录
     */
    private String dataDir;

    /**
     * 文件上传目录
     */
    private String deleteDir;

    public String getTempDir() {
        return tempDir;
    }

    public void setTempDir(String tempDir) {
        this.tempDir = tempDir;
    }

    public String getTempUri() {
        return tempUri;
    }

    public void setTempUri(String tempUri) {
        this.tempUri = tempUri;
    }

    public String getApkDir() {
        return apkDir;
    }

    public void setApkDir(String apkDir) {
        this.apkDir = apkDir;
    }

    public String getDataDir() {
        return dataDir;
    }

    public void setDataDir(String dataDir) {
        this.dataDir = dataDir;
    }

    public String getDeleteDir() {
        return deleteDir;
    }

    public void setDeleteDir(String deleteDir) {
        this.deleteDir = deleteDir;
    }
}
