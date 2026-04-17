package com.xinyirun.fs.bean.entity.fs;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户传输设置表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("s_user_transfer_setting")
public class SUserTransferSettingEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 用户ID（关联m_user.id） */
    @TableField("user_id")
    private String user_id;

    /** 默认下载路径 */
    @TableField("download_location")
    private String download_location;

    /** 是否使用默认下载路径 0:每次询问 1:使用默认 */
    @TableField("is_default_download_location")
    private Boolean is_default_download_location;

    /** 下载速率限制（MB/S） */
    @TableField("download_speed_limit")
    private Integer download_speed_limit;

    /** 并发上传数量 */
    @TableField("concurrent_upload_quantity")
    private Integer concurrent_upload_quantity;

    /** 并发下载数量 */
    @TableField("concurrent_download_quantity")
    private Integer concurrent_download_quantity;

    /** 分片大小（字节，默认5MB） */
    @TableField("chunk_size")
    private Long chunk_size;

    @TableField(value = "c_time", fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NOT_EMPTY)
    private LocalDateTime c_time;

    @TableField(value = "u_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime u_time;

}
