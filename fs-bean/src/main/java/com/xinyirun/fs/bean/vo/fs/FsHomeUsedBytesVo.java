package com.xinyirun.fs.bean.vo.fs;

import lombok.Data;

import java.io.Serializable;

@Data
public class FsHomeUsedBytesVo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String date;

    private Double usedBytes;
}
