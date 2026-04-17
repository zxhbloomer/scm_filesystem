package com.xinyirun.fs.bean.vo.fs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Schema(name = "分享访问记录", description = "分享访问记录")
@EqualsAndHashCode(callSuper = false)
public class SFileShareAccessRecordVo implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String share_id;
    private String access_ip;
    private String access_address;
    private String browser;
    private String os;
    private LocalDateTime access_time;
}
