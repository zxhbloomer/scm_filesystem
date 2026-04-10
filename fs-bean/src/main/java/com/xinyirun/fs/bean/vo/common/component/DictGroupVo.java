package com.xinyirun.fs.bean.vo.common.component;

import com.xinyirun.fs.bean.config.base.v1.BaseVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author zxh
 * @date 2019/9/24
 */
@Data
@NoArgsConstructor
@Schema(name = "下拉选项的数据", description = "下拉选项的数据")
@EqualsAndHashCode(callSuper=false)
public class DictGroupVo extends BaseVo implements Serializable {

    private static final long serialVersionUID = 6232704158614451627L;
    /**
     * 组标签
     */
    private String label_code;

    /**
     * 组标签
     */
    private String label;

    private List<NameAndValueVo> options;

}
