package com.xinyirun.fs.bean.vo.fs;

import com.xinyirun.fs.bean.vo.common.condition.PageCondition;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@Schema(name = "存储平台定义", description = "存储平台定义")
@EqualsAndHashCode(callSuper = false)
public class SStoragePlatformVo implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String identifier;
    private String config_scheme;
    private String icon;
    private String link;
    private Integer is_default;
    private String desc;

    private PageCondition pageCondition;
}
