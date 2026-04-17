package com.xinyirun.fs.bean.entity.fs;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("s_diskfile")
public class SDiskfileEntity implements Serializable {

    private static final long serialVersionUID = 6954834835214513683L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 对外文件标识符 */
    @TableField("fileid")
    private String fileid;

    /** 存储对象key（OSS/本地等统一标识） */
    @TableField("object_key")
    private String object_key;

    /** 文件扩展名 */
    @TableField("file_ext")
    private String file_ext;

    /** 存储标准MIME类型 */
    @TableField("mime_type")
    private String mime_type;

    /** 是否目录 */
    @TableField("is_dir")
    private Boolean is_dir;

    /** 父目录ID，NULL表示根目录 */
    @TableField("parent_id")
    private String parent_id;

    /** 所属用户ID */
    @TableField("user_id")
    private String user_id;

    /** 文件MD5，用于秒传和完整性校验 */
    @TableField("content_md5")
    private String content_md5;

    /** 关联存储平台配置ID */
    @TableField("storage_platform_setting_id")
    private String storage_platform_setting_id;

    /** 文件名 */
    @TableField("file_name")
    private String file_name;

    /** 原始文件名 */
    @TableField("original_name")
    private String original_name;

    /** 文件显示别名（可重命名） */
    @TableField("display_name")
    private String display_name;

    /** 文件大小 */
    @TableField("file_size")
    private BigDecimal file_size;

    /** 上传时间 */
    @TableField("upload_date")
    private LocalDateTime upload_date;

    /** 软删除/回收站标志 */
    @TableField("is_deleted")
    private Boolean is_deleted;

    /** 删除时间（进入回收站时间） */
    @TableField("deleted_time")
    private LocalDateTime deleted_time;

    /** 最后访问时间 */
    @TableField("last_access_time")
    private LocalDateTime last_access_time;
}
