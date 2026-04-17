package com.xinyirun.fs.bean.vo.fs;

import com.alibaba.fastjson2.annotation.JSONField;
import com.xinyirun.fs.bean.vo.common.condition.PageCondition;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(name = "文件管理", description = "文件管理")
@EqualsAndHashCode(callSuper = false)
public class SDiskfileVo implements Serializable {

    private static final long serialVersionUID = -4556161673353080443L;

    /** 数据库自增主键，不对外暴露 */
    @JSONField(serialize = false)
    private Long id;

    /** 文件UUID，前端 FileItem.id 对应此字段 */
    @JSONField(name = "id", alternateNames = {"fileid"})
    private String fileid;

    @JSONField(name = "suffix", alternateNames = {"file_ext"})
    private String file_ext;

    @JSONField(name = "fileName", alternateNames = {"file_name"})
    private String file_name;

    @JSONField(name = "size", alternateNames = {"file_size"})
    private BigDecimal file_size;

    @JSONField(name = "updateTime", alternateNames = {"upload_date", "update_time"})
    private LocalDateTime upload_date;

    @JSONField(name = "objectKey", alternateNames = {"object_key"})
    private String object_key;

    @JSONField(name = "mimeType", alternateNames = {"mime_type"})
    private String mime_type;

    @JSONField(name = "isDir", alternateNames = {"is_dir"})
    private Boolean is_dir;

    @JSONField(name = "parentId", alternateNames = {"parent_id"})
    private String parent_id;

    @JSONField(name = "userId", alternateNames = {"user_id"})
    private String user_id;

    @JSONField(name = "contentMd5", alternateNames = {"content_md5"})
    private String content_md5;

    @JSONField(name = "storagePlatformSettingId", alternateNames = {"storage_platform_setting_id"})
    private String storage_platform_setting_id;

    @JSONField(name = "originalName", alternateNames = {"original_name"})
    private String original_name;

    @JSONField(name = "displayName", alternateNames = {"display_name"})
    private String display_name;

    @JSONField(name = "isDeleted", alternateNames = {"is_deleted"})
    private Boolean is_deleted;

    @JSONField(name = "deletedTime", alternateNames = {"deleted_time"})
    private LocalDateTime deleted_time;

    @JSONField(name = "lastAccessTime", alternateNames = {"last_access_time"})
    private LocalDateTime last_access_time;

    // ==================== 非数据库字段（操作用）====================
    /** 是否已收藏（LEFT JOIN s_file_favorite 得出） */
    @JSONField(name = "isFavorite", alternateNames = {"is_favorite"})
    private Boolean is_favorite;

    /** 批量操作时传入的文件ID列表 */
    private List<String> fileIds;

    /** 分页条件 */
    private PageCondition pageCondition;
}
