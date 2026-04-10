package com.xinyirun.fs.bean.config.base.v1;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName: BaseVo
 * @Description: TODO
 * @Author: zxh
 * @date: 2019/12/31
 * @Version: 1.0
 */
@Data
public class BaseVo implements Serializable {
    private static final long serialVersionUID = 8985689562789467734L;

    private String app_key;

    private String secret_key;
}
