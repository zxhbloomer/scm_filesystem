package com.xinyirun.fs.bean.entity.fs;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文件分享表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("s_file_share")
public class SFileShareEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 分享ID（UUID） */
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /** 分享人ID（关联m_user.id） */
    @TableField("user_id")
    private String user_id;

    /** 分享名称 */
    @TableField("share_name")
    private String share_name;

    /** 提取码（NULL表示无需提取码） */
    @TableField("share_code")
    private String share_code;

    /** 过期时间（NULL表示永久有效） */
    @TableField("expire_time")
    private LocalDateTime expire_time;

    /** 权限范围: preview,download（逗号分隔） */
    @TableField("scope")
    private String scope;

    /** 查看次数 */
    @TableField("view_count")
    private Integer view_count;

    /** 最大查看次数（NULL表示无限制） */
    @TableField("max_view_count")
    private Integer max_view_count;

    /** 下载次数 */
    @TableField("download_count")
    private Integer download_count;

    /** 最大下载次数（NULL表示无限制） */
    @TableField("max_download_count")
    private Integer max_download_count;

    @TableField(value = "c_time", fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NOT_EMPTY)
    private LocalDateTime c_time;

    @TableField(value = "u_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime u_time;

}
