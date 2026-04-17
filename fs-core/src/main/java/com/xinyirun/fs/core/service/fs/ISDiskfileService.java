package com.xinyirun.fs.core.service.fs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xinyirun.fs.bean.ao.result.DeleteResultAo;
import com.xinyirun.fs.bean.ao.result.UpdateResultAo;
import com.xinyirun.fs.bean.entity.fs.SDiskfileEntity;
import com.xinyirun.fs.bean.vo.fs.FsHomeVo;
import com.xinyirun.fs.bean.vo.fs.SFileFavoriteVo;
import com.xinyirun.fs.bean.vo.fs.SDiskfileVo;
import com.xinyirun.fs.core.service.base.v1.IBaseService;

import java.util.List;

/**
 * 文件管理 Service
 */
public interface ISDiskfileService extends IBaseService<SDiskfileEntity> {

    // ==================== 文件管理方法 ====================

    /** 分页查询文件列表 */
    IPage<SDiskfileVo> selectPage(SDiskfileVo searchCondition);

    /** 查询目录列表 */
    List<SDiskfileVo> selectDirs(String userId, String parentId);

    /** 获取目录层级路径（面包屑） */
    List<SDiskfileVo> selectDirectoryPath(String dirId);

    /** 创建目录 */
    SDiskfileVo createDirectory(SDiskfileVo vo);

    /** 文件重命名 */
    UpdateResultAo<Integer> rename(SDiskfileVo vo);

    /** 文件移动 */
    UpdateResultAo<Integer> move(SDiskfileVo vo);

    /** 软删除（移入回收站） */
    UpdateResultAo<Integer> softDelete(List<String> fileIds);

    // ==================== 回收站方法 ====================

    /** 分页查询回收站 */
    IPage<SDiskfileVo> selectRecyclePage(SDiskfileVo searchCondition);

    /** 从回收站恢复 */
    UpdateResultAo<Integer> restoreFromRecycle(List<String> fileIds);

    /** 永久删除 */
    DeleteResultAo<Integer> permanentlyDelete(List<String> fileIds);

    /** 清空回收站 */
    DeleteResultAo<Integer> clearRecycle(String userId);

    // ==================== 收藏方法 ====================

    /** 添加收藏 */
    List<SFileFavoriteVo> addFavorites(String userId, List<String> fileIds);

    /** 取消收藏 */
    UpdateResultAo<Integer> removeFavorites(String userId, List<String> fileIds);

    /** 按 fileid 查询单条 */
    SDiskfileVo selectByFileid(String fileid);

    // ==================== 首页统计 ====================

    /** 获取首页统计信息（unit: 1=KB,2=MB,3=GB；dateType: 0=近3月,1=近30天,2=近7天） */
    FsHomeVo getHomeInfo(String userId, Integer unit, Integer dateType);
}

