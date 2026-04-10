package com.xinyirun.fs.filemanager.config;

import com.xinyirun.fs.common.constant.SystemConstant;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.io.Serializable;

/**
 * @author zhangxh
 */
@Data
@Configuration
public class StorageProperties implements Serializable{

	private static final long serialVersionUID = -5521249690525854947L;

	@Value("${storage.fsName}")
	private String fsName = "file";
	/** 保存方式：本地磁盘、alioss */
	@Value("${storage.save_storage_type}")
	private String save_storage_type = SystemConstant.STORAGE_TYPE.LOCAL_DISK;

	/** backup保存方式：本地磁盘、alioss */
	@Value("${storage.backup_storage_type}")
	private String backup_storage_type;

}