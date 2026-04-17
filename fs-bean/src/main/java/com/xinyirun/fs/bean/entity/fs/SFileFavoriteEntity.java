package com.xinyirun.fs.bean.entity.fs;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文件收藏表（联合主键：user_id + file_id）
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("s_file_favorite")
public class SFileFavoriteEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID（关联m_user.id，联合主键之一） */
    @TableId(value = "user_id", type = IdType.INPUT)
    private String user_id;

    /** 文件ID（关联s_diskfile.fileid，联合主键之一） */
    @TableField("file_id")
    private String file_id;

    /** 收藏时间 */
    @TableField(value = "favorite_time", fill = FieldFill.INSERT)
    private LocalDateTime favorite_time;

}
