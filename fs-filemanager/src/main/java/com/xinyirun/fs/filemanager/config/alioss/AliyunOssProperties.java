package com.xinyirun.fs.filemanager.config.alioss;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.xinyirun.fs.filemanager.config.alioss.template.InnerUtils;
import lombok.Data;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.Map;

import static com.xinyirun.fs.filemanager.config.alioss.template.InnerUtils.checkArgument;


/**
 * 阿里云OSS配置属性
 */
@Data
public class AliyunOssProperties implements Serializable, InitializingBean {

    private static final long serialVersionUID = 4160369033522638794L;

    /**
     * 服务地址
     */
    @Value("${storage.alioss.aliendpoint}")
    private String endpoint;

    /**
     * 服务地址(内网)
     */
    private String internalEndpoint;

    /**
     * 区域id
     */
    private String regionId;

    /**
     * 访问标识
     */
    @Value("${storage.alioss.aliaccesskeyid}")
    private String accessKeyId;

    /**
     * 访问密钥
     */
    @Value("${storage.alioss.aliaccesskeysecret}")
    private String accessKeySecret;

    /**
     * 会话token
     */
    private String securityToken;

    /**
     * 授权信息
     */
    private String roleArn;

    /**
     * 自定义域名, bucket名称忽略大小写
     */
    @Value("${storage.alioss.alibucketCustomDomain}")
    private String bucketCustomDomain;

    /**
     * Bucket
     */
    @Value("${storage.alioss.alibucketname}")
    private String bucket;

    @Override
    public void afterPropertiesSet() {
        checkArgument(!StringUtils.isEmpty(endpoint), "'endpoint' can't be empty");
        checkArgument(!StringUtils.isEmpty(bucket), "'bucket' can't be empty");
    }

    /**
     * 获取请求到阿里云的服务地址, 内网地址优先
     */
    public String getRequestEndpoint() {
        if (this.internalEndpoint != null && this.internalEndpoint.length() > 0) {
            return internalEndpoint;
        }
        return endpoint;
    }

    /**
     * 获取访问访问前缀, 优先级: customDomain > endpoint
     */
    public String getHostByBucket(String bucket) {
        if (bucketCustomDomain != null) {
            return bucket;
        }
        return InnerUtils.generateHost(this.endpoint, bucket);
    }
}