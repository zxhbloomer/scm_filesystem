package com.xinyirun.fs.starter;

import com.xinyirun.fs.common.properies.FsConfigProperies;
import com.xinyirun.fs.filemanager.config.StorageProperties;
import com.xinyirun.fs.security.properties.FsSecurityProperties;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * @author zxh
 */
@SpringBootApplication(
    exclude = { DataSourceAutoConfiguration.class },
    scanBasePackages = {
            "com.xinyirun.fs.framework",
            "com.xinyirun.fs.*",
            "com.xinyirun.fs.common",
            "com.xinyirun.fs.security",
            "com.xinyirun.fs.redis",
            "com.xinyirun.fs.controller",
            "com.xinyirun.fs.api.controller",
            "com.xinyirun.fs.filemanager",
            "com.xinyirun.fs.filemanager.*"
        })
@EnableTransactionManagement
@EntityScan(basePackages = {"com.xinyirun.fs.*"})
@Slf4j
@EnableConfigurationProperties({FsSecurityProperties.class, FsConfigProperies.class})
@EnableCaching
@ServletComponentScan
@MapperScan(basePackages = {
        "com.xinyirun.fs.core.system.mapper",
        "com.xinyirun.fs.quartz.mapper",
})
public class FsServerStart {

    public static ConfigurableApplicationContext config;

    public static void main(String[] args) {
        log.info("-----------------------启动开始-------------------------");
        SpringApplication.run(FsServerStart.class, args);
        log.info("-----------------------启动完毕-------------------------");
    }
}
