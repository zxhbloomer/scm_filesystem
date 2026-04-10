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
@Schema(name = "共通组件数据，下拉选项", description = "共通组件数据，下拉选项")
@EqualsAndHashCode(callSuper=false)
public class FsComponentVo extends BaseVo implements Serializable {
    private static final long serialVersionUID = -5919960965277527060L;

    /**
     * 下拉选项卡：删除类型字典
     */
    private List<NameAndValueVo> select_component_delete_map_normal;

    /**
     * 下拉选项卡：删除类型字典，不包含删除
     */
    private List<NameAndValueVo> select_component_delete_map_only_used_data;
}
