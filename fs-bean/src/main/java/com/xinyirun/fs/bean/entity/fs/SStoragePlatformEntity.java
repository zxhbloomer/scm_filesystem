package com.xinyirun.fs.bean.entity.fs;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 存储平台定义表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("s_storage_platform")
public class SStoragePlatformEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 存储平台名称 */
    @TableField("name")
    private String name;

    /** 存储平台标识符（唯一） */
    @TableField("identifier")
    private String identifier;

    /** 存储平台配置描述schema（JSON） */
    @TableField("config_scheme")
    private String config_scheme;

    /** 存储平台图标 */
    @TableField("icon")
    private String icon;

    /** 存储平台官网链接 */
    @TableField("link")
    private String link;

    /** 是否系统内置平台 0:否 1:是 */
    @TableField("is_default")
    private Integer is_default;

    /** 存储平台描述（`desc` 为 SQL 保留字，需反引号转义） */
    @TableField("`desc`")
    private String desc;

}
