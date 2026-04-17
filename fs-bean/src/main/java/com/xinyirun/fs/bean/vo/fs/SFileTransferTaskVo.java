package com.xinyirun.fs.bean.vo.fs;

import com.alibaba.fastjson2.annotation.JSONField;
import com.xinyirun.fs.bean.vo.common.condition.PageCondition;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Schema(name = "传输任务", description = "传输任务（上传/下载）")
@EqualsAndHashCode(callSuper = false)
public class SFileTransferTaskVo implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

    @JSONField(name = "taskId", alternateNames = {"task_id"})
    private String task_id;

    @JSONField(name = "uploadId", alternateNames = {"upload_id"})
    private String upload_id;

    @JSONField(name = "parentId", alternateNames = {"parent_id"})
    private String parent_id;

    @JSONField(name = "userId", alternateNames = {"user_id"})
    private String user_id;

    @JSONField(name = "storagePlatformSettingId", alternateNames = {"storage_platform_setting_id"})
    private String storage_platform_setting_id;

    @JSONField(name = "objectKey", alternateNames = {"object_key"})
    private String object_key;

    @JSONField(name = "fileId", alternateNames = {"file_id"})
    private String file_id;

    @JSONField(name = "fileName", alternateNames = {"file_name"})
    private String file_name;

    @JSONField(name = "fileSize", alternateNames = {"file_size"})
    private Long file_size;

    @JSONField(name = "fileMd5", alternateNames = {"file_md5"})
    private String file_md5;

    private String suffix;

    @JSONField(name = "mimeType", alternateNames = {"mime_type"})
    private String mime_type;

    @JSONField(name = "totalChunks", alternateNames = {"total_chunks"})
    private Integer total_chunks;

    @JSONField(name = "taskType", alternateNames = {"task_type"})
    private String task_type;

    @JSONField(name = "uploadedChunks", alternateNames = {"uploaded_chunks"})
    private Integer uploaded_chunks;

    @JSONField(name = "chunkSize", alternateNames = {"chunk_size"})
    private Long chunk_size;

    @JSONField(name = "uploadedSize", alternateNames = {"uploaded_size"})
    private Long uploaded_size;

    /** 状态：uploading/paused/completed/failed/cancelled */
    private String status;

    @JSONField(name = "errorMsg", alternateNames = {"error_msg"})
    private String error_msg;

    @JSONField(name = "startTime", alternateNames = {"start_time"})
    private LocalDateTime start_time;

    @JSONField(name = "completeTime", alternateNames = {"complete_time"})
    private LocalDateTime complete_time;

    @JSONField(name = "cTime", alternateNames = {"c_time"})
    private LocalDateTime c_time;

    @JSONField(name = "uTime", alternateNames = {"u_time"})
    private LocalDateTime u_time;

    private PageCondition pageCondition;
}
