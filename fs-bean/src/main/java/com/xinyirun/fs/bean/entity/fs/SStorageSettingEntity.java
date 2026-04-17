package com.xinyirun.fs.bean.entity.fs;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 存储平台用户配置表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("s_storage_setting")
public class SStorageSettingEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 配置ID（UUID） */
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /** 存储平台标识符（关联s_storage_platform.identifier） */
    @TableField("platform_identifier")
    private String platform_identifier;

    /** 存储配置（JSON，含endpoint/bucket/key等） */
    @TableField("config_data")
    private String config_data;

    /** 是否启用 0:否 1:是 */
    @TableField("enabled")
    private Boolean enabled;

    /** 所属用户ID（关联m_user.id） */
    @TableField("user_id")
    private String user_id;

    /** 备注 */
    @TableField("remark")
    private String remark;

    /** 逻辑删除 0:未删除 1:已删除 */
    @TableLogic
    @TableField("deleted")
    private Boolean deleted;

    @TableField(value = "c_time", fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NOT_EMPTY)
    private LocalDateTime c_time;

    @TableField(value = "u_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime u_time;

}
