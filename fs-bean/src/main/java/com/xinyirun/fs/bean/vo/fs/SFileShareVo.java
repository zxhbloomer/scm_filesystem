package com.xinyirun.fs.bean.vo.fs;

import com.alibaba.fastjson2.annotation.JSONField;
import com.xinyirun.fs.bean.vo.common.condition.PageCondition;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@Schema(name = "文件分享", description = "文件分享")
@EqualsAndHashCode(callSuper = false)
public class SFileShareVo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;

    @JSONField(name = "userId", alternateNames = {"user_id"})
    private String user_id;

    @JSONField(name = "shareName", alternateNames = {"share_name"})
    private String share_name;

    @JSONField(name = "shareCode", alternateNames = {"share_code"})
    private String share_code;

    @JSONField(name = "expireTime", alternateNames = {"expire_time"})
    private LocalDateTime expire_time;

    private String scope;

    @JSONField(name = "viewCount", alternateNames = {"view_count"})
    private Integer view_count;

    @JSONField(name = "maxViewCount", alternateNames = {"max_view_count"})
    private Integer max_view_count;

    @JSONField(name = "downloadCount", alternateNames = {"download_count"})
    private Integer download_count;

    @JSONField(name = "maxDownloadCount", alternateNames = {"max_download_count"})
    private Integer max_download_count;

    @JSONField(name = "cTime", alternateNames = {"c_time"})
    private LocalDateTime c_time;

    @JSONField(name = "uTime", alternateNames = {"u_time"})
    private LocalDateTime u_time;

    /** 分享包含的文件ID列表（创建分享时传入） */
    @JSONField(name = "fileIds", alternateNames = {"file_ids"})
    private List<String> file_ids;

    // ==================== 计算字段（非数据库列）====================

    /** 是否永久有效（expire_time == null） */
    @JSONField(name = "isPermanent")
    private Boolean is_permanent;

    /** 分享文件数量 */
    @JSONField(name = "fileCount")
    private Integer file_count;

    /** 创建时间（映射 c_time） */
    @JSONField(name = "createdAt")
    private LocalDateTime created_at;

    /** 是否有提取码 */
    @JSONField(name = "hasCheckCode")
    private Boolean has_check_code;

    /** 是否已过期 */
    @JSONField(name = "isExpire")
    private Boolean is_expire;

    /** 有效期类型（前端传入，1-7天 2-30天 3-自定义 4-永久） */
    @JSONField(name = "expireType")
    private Integer expire_type;

    /** 是否需要提取码（前端传入） */
    @JSONField(name = "needShareCode", alternateNames = {"need_share_code"})
    private Boolean need_share_code;

    private PageCondition pageCondition;
}
