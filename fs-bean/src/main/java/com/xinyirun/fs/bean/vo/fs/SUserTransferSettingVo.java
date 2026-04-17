package com.xinyirun.fs.bean.vo.fs;

import com.xinyirun.fs.bean.vo.common.condition.PageCondition;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Schema(name = "用户传输设置", description = "用户传输设置")
@EqualsAndHashCode(callSuper = false)
public class SUserTransferSettingVo implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String user_id;
    private String download_location;
    private Boolean is_default_download_location;
    private Integer download_speed_limit;
    private Integer concurrent_upload_quantity;
    private Integer concurrent_download_quantity;
    private Long chunk_size;
    private LocalDateTime c_time;
    private LocalDateTime u_time;

    private PageCondition pageCondition;
}
