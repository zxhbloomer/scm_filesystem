package com.xinyirun.fs.bean.bo.sys.app;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * app配置表
 * </p>
 *
 * @author
 * @since 2021-09-23
 */
@Data
public class SAppConfigBo implements Serializable {

    private static final long serialVersionUID = -6059645518221885680L;

    /**
     * 主键id
     */
    private Integer id;

    /**
     * 编号
     */
    private String code;

    /**
     * app_key
     */
    private String app_key;

    /**
     * 秘钥
     */
    private String secret_key;

    /**
     * url
     */
    private String base_uri;

    /**
     * app名称
     */
    private String name;

    /**
     * app简称
     */
    private String short_name;

    /**
     * 创建时间
     */
    private LocalDateTime c_time;

    /**
     * 修改时间
     */
    private LocalDateTime u_time;

    /**
     * 创建人id
     */
    private Long c_id;

    /**
     * 修改人id
     */
    private Long u_id;

}
