package com.xinyirun.fs.core.serviceimpl.fs;

import com.xinyirun.fs.bean.entity.fs.SDiskfileEntity;
import com.xinyirun.fs.core.mapper.fs.SDiskfileMapper;
import com.xinyirun.fs.core.service.fs.IFsUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 文件上传服务实现 — 只写 s_diskfile，存储上传由 controller 层完成
 */
@Service
public class FsUploadServiceImpl implements IFsUploadService {

    @Autowired
    private SDiskfileMapper diskfileMapper;

    @Override
    public void saveDiskfile(SDiskfileEntity diskfile) {
        diskfileMapper.insert(diskfile);
    }
}
