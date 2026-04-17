package com.xinyirun.fs.bean.entity.fs;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 分享访问记录表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("s_file_share_access_record")
public class SFileShareAccessRecordEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 分享ID（关联s_file_share.id） */
    @TableField("share_id")
    private String share_id;

    /** 访问IP */
    @TableField("access_ip")
    private String access_ip;

    /** 访问地址（IP解析的地理位置） */
    @TableField("access_address")
    private String access_address;

    /** 浏览器类型 */
    @TableField("browser")
    private String browser;

    /** 操作系统 */
    @TableField("os")
    private String os;

    /** 访问时间（自动填充，服务层无需手动设置） */
    @TableField(value = "access_time", fill = FieldFill.INSERT)
    private LocalDateTime access_time;

}
