package com.xinyirun.fs.core.service.sys.config.dict;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xinyirun.fs.bean.entity.sys.config.dict.SDictTypeEntity;
import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.ao.result.UpdateResultAo;
import com.xinyirun.fs.bean.vo.sys.config.dict.SDictTypeVo;
import com.xinyirun.fs.core.service.base.v1.IBaseService;

import java.util.List;

/**
 * <p>
 * 字典类型表、字典主表 服务类
 * </p>
 *
 * @author zxh
 * @since 2019-08-23
 */
public interface ISDictTypeService extends IBaseService<SDictTypeEntity> {
    /**
     * 获取列表，页面查询
     */
    IPage<SDictTypeEntity> selectPage(SDictTypeVo searchCondition) ;

    /**
     * 获取所有数据
     */
    List<SDictTypeEntity> select(SDictTypeVo searchCondition) ;

    /**
     * 获取所选id的数据
     */
    List<SDictTypeVo> selectIdsIn(List<SDictTypeVo> searchCondition) ;

    /**
     * 批量导入
     */
    boolean saveBatches(List<SDictTypeEntity> entityList);

    /**
     * 批量删除复原
     * @param searchCondition
     * @return
     */
    void deleteByIdsIn(List<SDictTypeVo> searchCondition);

    /**
     * 插入一条记录（选择字段，策略插入）
     * @param entity 实体对象
     * @return
     */
    InsertResultAo<Integer> insert(SDictTypeEntity entity);

    /**
     * 更新一条记录（选择字段，策略更新）
     * @param entity 实体对象
     * @return
     */
    UpdateResultAo<Integer> update(SDictTypeEntity entity);

    /**
     * 通过code查询
     *
     */
    List<SDictTypeVo> selectByCode(String code);
}
