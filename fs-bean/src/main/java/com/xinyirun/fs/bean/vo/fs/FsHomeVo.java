package com.xinyirun.fs.bean.vo.fs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@Schema(name = "首页统计信息", description = "首页统计信息")
@EqualsAndHashCode(callSuper = false)
public class FsHomeVo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 已使用存储（已按 unit 转换后的数值） */
    private Double usedStorage;

    /** 单位标签：KB / MB / GB */
    private String unit;

    /** 文件总数 */
    private Long fileCount;

    /** 目录总数 */
    private Long dirCount;

    /** 分享总数 */
    private Long shareCount;

    /** 最近上传的文件列表 */
    private List<SDiskfileVo> recentFiles;

    /** 存储增长时序数据 */
    private List<FsHomeUsedBytesVo> usedBytes;
}
