package com.xinyirun.fs.filemanager.impl;

import com.xinyirun.fs.bean.entity.sys.app.SAppConfigEntity;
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
public class LocalStorageService implements StorageSystem, Serializable {

    private static final long serialVersionUID = -6455056057046330922L;

    private  String strRootPath;

    @Autowired
    private StorageProperties storageProperties;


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
            File tmpFile = new File(filePath);
            File parentDir = tmpFile.getParentFile();
            if ((parentDir != null) && (!parentDir.exists())) {
                if(!parentDir.mkdirs()) {
                    throw new StorageException("生成文件发生错误");
                }
            }
            multipartFile.transferTo(new File(tmpFile.getAbsolutePath()).toPath());
            return filePath;
        } catch (IOException e) {
            throw new StorageException("保存文件发生错误：" + filename, e);
        }
    }

    @Override
    public String backupStore(String filePath, MultipartFile file) {
        return null;
    }

    @Override
    public String fixStore(String filePath, MultipartFile file) {
        return null;
    }

    /**
     * 获取保存路径
     */
    public String generateServerPath(String fileUuid, String fileName) {
        if (fileUuid == null) {
            return null;
        }
        int modulus = getFileIdModulus(fileUuid);
        String today = DateTimeUtil.dateTime();
        String thisYear = DateTimeUtil.getYear();

        StringBuffer resumePath = new StringBuffer();
        resumePath.append(thisYear).append(File.separator).append(today).append(File.separator).append(modulus)
            .append(File.separator).append(fileUuid).append(File.separator).append(fileName);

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
        String absoluteHostPath = filePath + File.separator + generateServerPath(fileUuid, fileName);

        return absoluteHostPath;
    }
}
