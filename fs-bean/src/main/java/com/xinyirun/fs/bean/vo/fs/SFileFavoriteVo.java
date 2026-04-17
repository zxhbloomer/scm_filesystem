package com.xinyirun.fs.bean.vo.fs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Schema(name = "文件收藏", description = "文件收藏")
@EqualsAndHashCode(callSuper = false)
public class SFileFavoriteVo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String user_id;
    private String file_id;
    private LocalDateTime favorite_time;

    /** 关联查询：文件名 */
    private String file_name;
    /** 关联查询：文件扩展名 */
    private String file_ext;
    /** 关联查询：是否目录 */
    private Boolean is_dir;
}
