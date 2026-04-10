package com.xinyirun.fs.filemanager.config.alioss;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.CredentialsProvider;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.aliyun.oss.common.auth.STSAssumeRoleSessionCredentialsProvider;
import com.aliyuncs.auth.AlibabaCloudCredentials;
import com.aliyuncs.auth.BasicSessionCredentials;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.profile.IClientProfile;
import com.xinyirun.fs.filemanager.config.alioss.template.AliyunOssTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import static com.xinyirun.fs.filemanager.config.alioss.template.InnerUtils.checkArgument;

/**
 * 阿里云OSS自动配置类
 */
@Slf4j
@Configuration
@ConditionalOnProperty( name = "enabled", havingValue = "true", matchIfMissing = true)
public class AliyunOssAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public OSS aliyunOssClient(AliyunOssProperties properties, CredentialsProvider credentialsProvider) {
        return new OSSClientBuilder().build(properties.getEndpoint(), credentialsProvider, clientBuilderConfiguration());
    }

    @Bean
    @ConditionalOnMissingBean
    public ClientBuilderConfiguration clientBuilderConfiguration(){
        ClientBuilderConfiguration clientBuilderConfiguration = new ClientBuilderConfiguration();
        // 设置OSSClient使用的最大连接数，默认1024
        clientBuilderConfiguration.setMaxConnections(512);
        // 设置请求超时时间，默认50秒
        clientBuilderConfiguration.setSocketTimeout(60 * 1000);
        // 设置失败请求重试次数，默认3次
        clientBuilderConfiguration.setMaxErrorRetry(3);
        return clientBuilderConfiguration;
    }

    @Bean
    @ConditionalOnMissingBean
    public AliyunOssProperties aliyunOssProperties() {
        log.debug("初始化阿里云OSS配置");
        return new AliyunOssProperties();
    }

    @Bean
    @ConditionalOnMissingBean
    public CredentialsProvider aliyunOssCredentialsProvider(AliyunOssProperties properties) throws ClientException {
        checkArgument(!StringUtils.isEmpty(properties.getAccessKeyId()), "'accessKeyId' can't be empty");
        checkArgument(!StringUtils.isEmpty(properties.getAccessKeySecret()), "'accessKeySecret' can't be empty");
        if (!StringUtils.isEmpty(properties.getRoleArn())) {
            checkArgument(!StringUtils.isEmpty(properties.getRegionId()), "'regionId' can't be empty");
        }

        String requestEndpoint = properties.getRequestEndpoint();
        if (!StringUtils.isEmpty(properties.getRoleArn())) {
            DefaultProfile.addEndpoint("", properties.getRegionId(), "OSS", requestEndpoint);
            AlibabaCloudCredentials cdl = new BasicSessionCredentials(properties.getAccessKeyId(),
                    properties.getAccessKeySecret(), properties.getSecurityToken());
            IClientProfile profile = DefaultProfile
                    .getProfile(properties.getRegionId(), properties.getAccessKeyId(), properties.getSecurityToken());
            return new STSAssumeRoleSessionCredentialsProvider(cdl, properties.getRoleArn(), profile);
        } else {
            return new DefaultCredentialProvider(properties.getAccessKeyId(),
                    properties.getAccessKeySecret(), properties.getSecurityToken());
        }
    }

    @Bean
    @ConditionalOnMissingBean
    public AliyunOssTemplate aliyunOssTemplate(OSS oss, AliyunOssProperties properties) {
        return new AliyunOssTemplate(oss, properties);
    }

}
