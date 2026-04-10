package com.xinyirun.fs.bean.vo;

import com.xinyirun.fs.bean.config.base.v1.BaseVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * <p>
 * 短信验证码
 * </p>
 *
 * @author zxh
 * @since 2019-12-09
 */
@Data
@Schema(name = "短信验证码", description = "短信验证码")
@EqualsAndHashCode(callSuper=false)
public class SSmsCodeVo extends BaseVo implements Serializable {

    private static final long serialVersionUID = -3343310432986309357L;

    private String mobile;

    private String sms_code;

}
