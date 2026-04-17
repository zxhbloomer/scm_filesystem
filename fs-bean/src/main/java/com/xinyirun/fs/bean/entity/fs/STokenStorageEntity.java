package com.xinyirun.fs.bean.entity.fs;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("s_token_storage")
public class STokenStorageEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableField("token_id")
    private String token_id;

    @TableField("setting_id")
    private String setting_id;

    @TableField("weight")
    private Integer weight;
}
