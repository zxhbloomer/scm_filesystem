package com.xinyirun.fs.bean.entity.fs;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 传输任务表（上传/下载）
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("s_file_transfer_task")
public class SFileTransferTaskEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 任务ID（UUID） */
    @TableField("task_id")
    private String task_id;

    /** 分片上传唯一ID（OSS multipart upload id） */
    @TableField("upload_id")
    private String upload_id;

    /** 目标父目录ID */
    @TableField("parent_id")
    private String parent_id;

    /** 用户ID（关联m_user.id） */
    @TableField("user_id")
    private String user_id;

    /** 存储平台配置ID */
    @TableField("storage_platform_setting_id")
    private String storage_platform_setting_id;

    /** 存储对象key */
    @TableField("object_key")
    private String object_key;

    /** 下载任务关联的文件ID */
    @TableField("file_id")
    private String file_id;

    /** 文件名 */
    @TableField("file_name")
    private String file_name;

    /** 文件大小（字节） */
    @TableField("file_size")
    private Long file_size;

    /** 文件MD5 */
    @TableField("file_md5")
    private String file_md5;

    /** 文件扩展名 */
    @TableField("suffix")
    private String suffix;

    /** MIME类型 */
    @TableField("mime_type")
    private String mime_type;

    /** 总分片数 */
    @TableField("total_chunks")
    private Integer total_chunks;

    /** 任务类型：upload/download */
    @TableField("task_type")
    private String task_type;

    /** 已上传分片数 */
    @TableField("uploaded_chunks")
    private Integer uploaded_chunks;

    /** 分片大小（默认5MB） */
    @TableField("chunk_size")
    private Long chunk_size;

    /** 已上传大小（字节） */
    @TableField("uploaded_size")
    private Long uploaded_size;

    /** 状态：uploading/paused/completed/failed/cancelled */
    @TableField("status")
    private String status;

    /** 错误信息 */
    @TableField("error_msg")
    private String error_msg;

    /** 开始时间 */
    @TableField("start_time")
    private LocalDateTime start_time;

    /** 完成时间 */
    @TableField("complete_time")
    private LocalDateTime complete_time;

    @TableField(value = "c_time", fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NOT_EMPTY)
    private LocalDateTime c_time;

    @TableField(value = "u_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime u_time;

}
