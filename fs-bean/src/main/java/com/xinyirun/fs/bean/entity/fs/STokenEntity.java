package com.xinyirun.fs.bean.entity.fs;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("s_token")
public class STokenEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    @TableField("name")
    private String name;

    @TableField("secret_key")
    private String secret_key;

    @TableField("status")
    private Integer status;

    @TableField("strategy")
    private String strategy;

    @TableField("owner_user_id")
    private String owner_user_id;

    @TableField("expire_time")
    private LocalDateTime expire_time;

    @TableField("allow_ips")
    private String allow_ips;

    @TableField("quota")
    private Integer quota;

    @TableField("used_quota")
    private Integer used_quota;

    @TableField("remark")
    private String remark;

    @TableLogic
    @TableField("deleted")
    private Boolean deleted;

    @TableField(value = "c_time", fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NOT_EMPTY)
    private LocalDateTime c_time;

    @TableField(value = "u_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime u_time;
}
