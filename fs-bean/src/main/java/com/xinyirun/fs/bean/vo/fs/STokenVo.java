package com.xinyirun.fs.bean.vo.fs;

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
@Schema(name = "令牌管理", description = "令牌管理")
@EqualsAndHashCode(callSuper = false)
public class STokenVo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String secret_key;
    private Integer status;
    private String strategy;
    private String owner_user_id;
    private LocalDateTime expire_time;
    private String allow_ips;
    private Integer quota;
    private Integer used_quota;
    private String remark;
    private LocalDateTime c_time;
    private LocalDateTime u_time;

    private List<TokenStorageItem> storages;

    @Data
    public static class TokenStorageItem {
        private String setting_id;
        private Integer weight;
        private Boolean setting_enabled;
        private String platform_name;
        private String platform_identifier;
        private String remark;
    }

    private PageCondition pageCondition;
}
