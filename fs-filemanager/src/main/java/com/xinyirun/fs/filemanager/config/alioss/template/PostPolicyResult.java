package com.xinyirun.fs.filemanager.config.alioss.template;

import lombok.Data;

import java.io.Serializable;

/**
 * 客户端获取上传Policy加密结果
 */
@Data
public class PostPolicyResult implements Serializable {

    private static final long serialVersionUID = 2856434601763422042L;
    /**
     * 服务端点
     */
    private String endpoint;

    /**
     * 上传的bucket
     */
    private String bucket;

    /**
     * 主机地址, 用于拼接URL
     */
    private String host;

    /**
     * 过期时间
     */
    private Long expireAt;

    private String accessKeyId;

    private String policy;

    private String signature;

    private String key;


}