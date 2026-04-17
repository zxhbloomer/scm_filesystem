package com.xinyirun.fs.core.service.fs;

import com.xinyirun.fs.bean.entity.fs.SDiskfileEntity;

/**
 * 文件上传服务 — 只负责写 s_diskfile，不涉及存储后端
 */
public interface IFsUploadService {

    /**
     * 将已上传成功的文件元数据保存到 s_diskfile
     */
    void saveDiskfile(SDiskfileEntity diskfile);
}
