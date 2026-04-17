package com.xinyirun.fs.bean.vo.fs;

import lombok.Data;
import java.io.Serializable;

@Data
public class UploadResultVo implements Serializable {
    private static final long serialVersionUID = 1L;
    private String fileId;
    private String fileName;
    private Long fileSize;
    private String objectKey;
}
