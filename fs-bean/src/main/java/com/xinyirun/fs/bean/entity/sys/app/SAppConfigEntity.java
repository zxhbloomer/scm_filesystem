package com.xinyirun.fs.bean.entity.sys.app;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 
 * </p>
 *
 * @author htt
 * @since 2021-11-08
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("s_app_config")
public class SAppConfigEntity implements Serializable {

    private static final long serialVersionUID = -8911457608536025240L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * app_key
     */
    @TableField("app_key")
    private String app_key;

    /**
     * 秘钥
     */
    @TableField("secret_key")
    private String secret_key;

    /**
     * base_uri
     */
    @TableField("base_uri")
    private String base_uri;

    /**
     * internal_uri
     */
    @TableField("internal_uri")
    private String internal_uri;

    /**
     * url
     */
    @TableField("alioss_uri")
    private String alioss_uri;

    /**
     * 名称
     */
    @TableField("name")
    private String name;

    /**
     * 创建时间
     */
    @TableField("create_dt")
    private LocalDateTime createDt;

    /**
     * 存储路径
     */
    @TableField("location")
    private String location;

}
