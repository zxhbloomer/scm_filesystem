package com.xinyirun.fs.bean.interfaces.upload;

import com.xinyirun.fs.bean.config.base.v1.BaseVo;
import lombok.Data;

import java.io.Serializable;

@Data
public class IfParamVo extends BaseVo implements Serializable {

    private static final long serialVersionUID = -3052365142417933759L;

    private String credit_no;
}
