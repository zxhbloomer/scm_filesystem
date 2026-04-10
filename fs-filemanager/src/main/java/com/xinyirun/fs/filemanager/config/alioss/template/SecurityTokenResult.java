package com.xinyirun.fs.filemanager.config.alioss.template;

import lombok.Data;

import java.io.Serializable;

/**
 * STS临时授权信息
 */
@Data
public class SecurityTokenResult implements Serializable {

    private static final long serialVersionUID = 7525504057650135990L;

    /**
     * 服务端点
     */
    private String endpoint;

    /**
     * 上传的bucket
     */
    private String bucket;

    /**
     * 主机地址, 用于拼接URL, 自定义域名优先
     */
    private String host;

    /**
     * 访问标识
     */
    private String accessKeyId;

    /**
     * 访问密钥
     */
    private String accessKeySecret;

    /**
     * 访问Token
     */
    private String securityToken;

    /**
     * 过期时间
     */
    private Long expireAt;

}
