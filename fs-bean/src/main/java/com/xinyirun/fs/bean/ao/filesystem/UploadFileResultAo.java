package com.xinyirun.fs.bean.ao.filesystem;

import lombok.Data;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import com.alibaba.fastjson2.annotation.JSONField;

import java.io.Serializable;

/**
 * @author zhangxh
 */
@Slf4j
@ToString
@Data
public class UploadFileResultAo implements Serializable {
    
    private static final long serialVersionUID = 8635445946763573047L;
    /**
     * 文件ID（JSON序列化为 fileId 保持向后兼容）
     */
    @JSONField(name = "fileId")
    private String fileUuid;
    /**
     * 文件名
     */
    private String fileName;
    /**
     * 文件大小(B)
     */
    private Long file_size;
    /**
     * uri Disk
     */
//    private String uriDisk;

    /**
     * 除了disk，其他的类型
     * mongodb,qiniu,fastdfs,alioss
     */
//    private String fsType;

    /**
     * url fs
     */
    private String url;


    /**
     * 内网url fs
     */
    private String internal_url;

    /**
     * 除了disk，其他的类型
     * mongodb,qiniu,fastdfs,alioss所对应的url
     */
//    private String fsType2Url;

//    public String toString()
//    {
//        StringBuffer result = new StringBuffer().append(getClass().getName()).append(": fileUuid = '").append(this.fileUuid).append("'").append(", fileName = '").append(this.fileName).append("'").append(", fileSize = ").append(this.fileSize).append("'");
//
//        return result.toString();
//    }
}
