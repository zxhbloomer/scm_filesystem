package com.xinyirun.fs.bean.entity.fs;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 分享文件关联表（联合主键：share_id + file_id）
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("s_file_share_item")
public class SFileShareItemEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 分享ID（关联s_file_share.id，联合主键之一） */
    @TableId(value = "share_id", type = IdType.INPUT)
    private String share_id;

    /** 文件/文件夹ID（关联s_diskfile.fileid，联合主键之一） */
    @TableField("file_id")
    private String file_id;

    /** 创建时间 */
    @TableField(value = "c_time", fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NOT_EMPTY)
    private LocalDateTime c_time;

}
