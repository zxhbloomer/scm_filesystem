package com.xinyirun.fs.core.serviceimpl.common;

import com.xinyirun.fs.bean.vo.common.component.DictConditionVo;
import com.xinyirun.fs.bean.vo.common.component.DictGroupVo;
import com.xinyirun.fs.bean.vo.common.component.NameAndValueVo;
import com.xinyirun.fs.bean.vo.common.component.FsComponentVo;
import com.xinyirun.fs.common.constant.SystemConstant;
import com.xinyirun.fs.common.constant.FsDictConstant;
import com.xinyirun.fs.core.mapper.common.CommonComponentMapper;
import com.xinyirun.fs.core.serviceimpl.base.v1.BaseServiceImpl;
import com.xinyirun.fs.core.service.common.ICommonComponentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 字典数据表 服务实现类
 * </p>
 *
 * @author zxh
 * @since 2019-08-23
 */
@Service
public class CommonComponentServiceImpl extends BaseServiceImpl<CommonComponentMapper, NameAndValueVo> implements
    ICommonComponentService {

    @Autowired
    private CommonComponentMapper mapper;

    /**
     * 获取所有的下拉选项的数据bean
     * @return
     */
    @Override
    public FsComponentVo getAllSelectComponentBean(){
        FsComponentVo vo = new FsComponentVo();
        vo.setSelect_component_delete_map_normal(selectComponentDeleteMapNormal());
        vo.setSelect_component_delete_map_only_used_data(selectComponentDeleteMapOnlyUsedData());
        return vo;
    }

    /**
     * 下拉选项卡：删除类型字典
     * @return
     */
    @Override
    public List<NameAndValueVo> selectComponentDeleteMapNormal() {
        return mapper.getSelectDictDataNormal(FsDictConstant.DICT_SYS_DELETE_MAP);
    }

    /**
     * 下拉选项卡：删除类型字典
     * @return
     */
    @Override
    public List<NameAndValueVo> selectComponentDeleteMapOnlyUsedData() {
        return mapper.getSelectDictDataNormal(FsDictConstant.DICT_SYS_DELETE_MAP);
    }

    /**
     * 下拉选项卡：按参数查询
     * @return
     */
    @Cacheable(value = SystemConstant.CACHE_PC.CACHE_DICT_TYPE, key = "#condition.para")
    @Override
    public List<NameAndValueVo> selectComponent(DictConditionVo condition) {
        return mapper.getSelectDictDataNormal(condition.getPara());
    }

    /**
     * 下拉选项卡，按组：按参数查询
     * @return
     */
    @Override
    public List<DictGroupVo> selectGroupComponent(DictConditionVo condition) {
        return mapper.getSelectDictGroupDataNormal(condition.getPara());
    }

    /**
     * 下拉选项卡：按参数查询，包含filter
     * @return
     */
    @Override
    public List<NameAndValueVo> selectComponentFilter(DictConditionVo condition) {
        return mapper.getSelectDictDataNormalFilter(condition);
    }

    /**
     * 根据字典类型，字典编码，获取字典值
     * @return
     */
    @Override
    public String getDictName(String code, String dict_value) {
        return mapper.getDictName(code, dict_value);
    }
}
