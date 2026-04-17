package com.xinyirun.fs.bean.vo.fs;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.xinyirun.fs.bean.vo.common.condition.PageCondition;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Schema(name = "存储平台用户配置", description = "存储平台用户配置")
@EqualsAndHashCode(callSuper = false)
public class SStorageSettingVo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonAlias("settingId")
    private String id;

    @JsonAlias("platformIdentifier")
    private String platform_identifier;

    @JsonAlias("configData")
    private String config_data;

    private Boolean enabled;
    private String user_id;
    private String remark;
    private Boolean deleted;
    private LocalDateTime c_time;
    private LocalDateTime u_time;

    /** 关联查询：平台名称 */
    private String platform_name;
    /** 关联查询：平台图标 */
    private String platform_icon;
    /** 关联查询：平台配置schema */
    private String platform_config_scheme;
    /** 关联查询：平台官网链接 */
    private String platform_link;
    /** 关联查询：平台描述 */
    private String platform_desc;

    /** 前端期望的嵌套平台对象（序列化输出用） */
    @JsonProperty("storagePlatform")
    public StoragePlatformRef getStoragePlatform() {
        if (platform_identifier == null) return null;
        StoragePlatformRef ref = new StoragePlatformRef();
        ref.identifier = platform_identifier;
        ref.name = platform_name;
        ref.icon = platform_icon;
        ref.configScheme = platform_config_scheme;
        ref.link = platform_link;
        ref.desc = platform_desc;
        return ref;
    }

    @Data
    public static class StoragePlatformRef {
        public String identifier;
        public String name;
        public String icon;
        public String configScheme;
        public String link;
        public String desc;
    }

    private PageCondition pageCondition;
}
