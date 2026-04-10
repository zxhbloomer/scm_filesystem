package com.xinyirun.fs.core.serviceimpl.sys.config.config;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinyirun.fs.bean.entity.sys.config.config.SConfigEntity;
import com.xinyirun.fs.bean.ao.result.CheckResultAo;
import com.xinyirun.fs.bean.ao.result.DeleteResultAo;
import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.ao.result.UpdateResultAo;
import com.xinyirun.fs.bean.result.utils.v1.CheckResultUtil;
import com.xinyirun.fs.bean.result.utils.v1.DeleteResultUtil;
import com.xinyirun.fs.bean.result.utils.v1.InsertResultUtil;
import com.xinyirun.fs.bean.result.utils.v1.UpdateResultUtil;
import com.xinyirun.fs.bean.vo.sys.config.config.SConfigVo;
import com.xinyirun.fs.common.exception.BusinessException;
import com.xinyirun.fs.common.utils.bean.BeanUtilsSupport;
import com.xinyirun.fs.core.mapper.sys.config.config.SConfigMapper;
import com.xinyirun.fs.core.serviceimpl.base.v1.BaseServiceImpl;
import com.xinyirun.fs.core.service.sys.config.config.ISConfigService;
import com.xinyirun.fs.core.utils.mybatis.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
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
public class SConfigServiceImpl extends BaseServiceImpl<SConfigMapper, SConfigEntity> implements ISConfigService {

    @Autowired
    private SConfigMapper mapper;

    /**
     * 获取列表，页面查询
     *
     * @param searchCondition
     * @return
     */
    @Override
    public IPage<SConfigVo> selectPage(SConfigVo searchCondition) {
        // 分页条件
        Page<SConfigEntity> pageCondition =
                new Page(searchCondition.getPageCondition().getCurrent(), searchCondition.getPageCondition().getSize());
        // 通过page进行排序
        PageUtil.setSort(pageCondition, searchCondition.getPageCondition().getSort());
        return mapper.selectPage(pageCondition, searchCondition);
    }

    /**
     * 获取列表，查询所有数据
     *
     * @param searchCondition
     * @return
     */
    @Override
    public List<SConfigVo> select(SConfigVo searchCondition) {
        // 查询 数据
        List<SConfigVo> list = mapper.select(searchCondition);
        return list;
    }

    /**
     * 获取列表，根据id查询所有数据
     *
     * @param searchCondition
     * @return
     */
    @Override
    public List<SConfigEntity> selectIdsIn(List<SConfigVo> searchCondition) {
        // 查询 数据
        List<SConfigEntity> list = mapper.selectIdsIn(searchCondition);
        return list;
    }

    /**
     * 获取列表，根据id查询所有数据
     *
     * @param searchCondition
     * @return
     */
    @Override
    public List<SConfigVo> selectIdsInForExport(List<SConfigVo> searchCondition) {
        // 查询 数据
        List<SConfigVo> list = mapper.selectIdsInForExport(searchCondition);
        return list;
    }

    /**
     * 查询by id，返回结果
     *
     * @param id
     * @return
     */
    @Override
    public SConfigVo selectByid(Long id) {
        // 查询 数据
        return mapper.selectId(id);
    }

    /**
     * 批量导入逻辑
     *
     * @param entityList
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveBatches(List<SConfigEntity> entityList) {
        return super.saveBatch(entityList, 500);
    }


    /**
     * 插入一条记录（选择字段，策略插入）
     *
     * @param vo 实体对象
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public InsertResultAo<Integer> insert(SConfigVo vo) {
        // 插入前check
        CheckResultAo cr = checkLogic(vo.getName(), vo.getConfig_key(), CheckResultAo.INSERT_CHECK_TYPE);
        if (cr.isSuccess() == false) {
            throw new BusinessException(cr.getMessage());
        }

        // 插入逻辑保存
        SConfigEntity entity = (SConfigEntity) BeanUtilsSupport.copyProperties(vo, SConfigEntity.class);
        int rtn = mapper.insert(entity);
        vo.setId(entity.getId());

        // 插入逻辑保存
        return InsertResultUtil.OK(rtn);
    }

    /**
     * 更新一条记录（选择字段，策略更新）
     *
     * @param vo 实体对象
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public UpdateResultAo<Integer> update(SConfigVo vo) {
        // 更新前check
        CheckResultAo cr = checkLogic(vo.getName(), vo.getConfig_key(), CheckResultAo.UPDATE_CHECK_TYPE);
        if (cr.isSuccess() == false) {
            throw new BusinessException(cr.getMessage());
        }
        // 更新逻辑保存
        vo.setC_id(null);
        vo.setC_time(null);

        SConfigEntity entity = (SConfigEntity) BeanUtilsSupport.copyProperties(vo, SConfigEntity.class);
        return UpdateResultUtil.OK(mapper.updateById(entity));
    }

    /**
     * 获取列表，查询所有数据
     *
     * @param name
     * @return
     */
    @Override
    public List<SConfigEntity> selectByName(String name) {
        // 查询 数据
        List<SConfigEntity> list = mapper.selectByName(name);
        return list;
    }

    /**
     * 获取列表，查询所有数据
     *
     * @param key
     * @return
     */
    @Override
    public List<SConfigEntity> selectByKey(String key) {
        // 查询 数据
        List<SConfigEntity> list = mapper.selectByKey(key);
        return list;
    }

    @Override
    public SConfigEntity getDataByKey(String key) {
        // 查询 数据
        return mapper.getDataByKey(key);
    }

    /**
     * 获取列表，查询所有数据
     *
     * @param value
     * @return
     */
    @Override
    public List<SConfigEntity> selectByValue(String value) {
        // 查询 数据
        List<SConfigEntity> list = mapper.selectByValue(value);
        return list;
    }


    /**
     * check逻辑
     *
     * @return
     */
    public CheckResultAo checkLogic(String name, String key, String moduleType) {
        List<SConfigEntity> selectByName = selectByName(name);
        List<SConfigEntity> selectByKey = selectByKey(key);

        switch (moduleType) {
            case CheckResultAo.INSERT_CHECK_TYPE:
                // 新增场合，不能重复
                if (selectByName.size() >= 1) {
                    return CheckResultUtil.NG("新增保存出错：参数名称出现重复", name);
                }
                if (selectByKey.size() >= 1) {
                    return CheckResultUtil.NG("新增保存出错：参数键名出现重复", key);
                }
                break;
            case CheckResultAo.UPDATE_CHECK_TYPE:
                // 更新场合，不能重复设置
                if (selectByName.size() >= 2) {
                    return CheckResultUtil.NG("新增保存出错：参数名称出现重复", name);
                }
                if (selectByKey.size() >= 2) {
                    return CheckResultUtil.NG("新增保存出错：参数键名出现重复", key);
                }
                break;
            default:
        }
        return CheckResultUtil.OK();
    }


    /**
     * 批量删除复原
     *
     * @param searchCondition
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public DeleteResultAo<Integer> realDeleteByIdsIn(List<SConfigVo> searchCondition) {
        List<Long> idList = new ArrayList<>();
        searchCondition.forEach(bean -> {
            idList.add(bean.getId());
        });
        int result=mapper.deleteBatchIds(idList);
        return DeleteResultUtil.OK(result);
    }

    /**
     * 批量删除复原
     * @param searchCondition
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void enabledByIdsIn(List<SConfigVo> searchCondition) {
        List<SConfigEntity> list = mapper.selectIdsIn(searchCondition);
        for(SConfigEntity entity : list) {
//            CheckResult cr;
//            if(entity.getIs_enable()){
//                /** 如果逻辑删除为true，表示为：页面点击了复原操作 */
//                cr = checkLogic(entity, CheckResult.UNDELETE_CHECK_TYPE);
//            } else {
//                /** 如果逻辑删除为false，表示为：页面点击了删除操作 */
//                cr = checkLogic(entity, CheckResult.DELETE_CHECK_TYPE);
//            }
//            if (cr.isSuccess() == false) {
//                throw new BusinessException(cr.getMessage());
//            }
            entity.setIs_enable(!entity.getIs_enable());
        }
        saveOrUpdateBatch(list, 500);
    }

}
