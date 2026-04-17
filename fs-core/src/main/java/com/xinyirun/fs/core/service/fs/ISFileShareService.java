package com.xinyirun.fs.core.service.fs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xinyirun.fs.bean.ao.result.DeleteResultAo;
import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.entity.fs.SFileShareEntity;
import com.xinyirun.fs.bean.vo.fs.SDiskfileVo;
import com.xinyirun.fs.bean.vo.fs.SFileShareVo;
import com.xinyirun.fs.core.service.base.v1.IBaseService;

import java.util.List;

public interface ISFileShareService extends IBaseService<SFileShareEntity> {

    IPage<SFileShareVo> selectPage(SFileShareVo searchCondition);

    SFileShareVo selectById_(String id);

    List<SFileShareVo> selectByUserId(String userId);

    InsertResultAo<SFileShareVo> insert(SFileShareVo vo);

    DeleteResultAo<Integer> cancelByIds(List<String> ids);

    /** 清空当前用户全部分享 */
    DeleteResultAo<Integer> clearByUserId(String userId);

    /** 验证分享提取码，返回是否正确 */
    boolean verifyShareCode(String shareId, String code);

    /** 获取分享内文件列表（支持子目录浏览） */
    List<SDiskfileVo> getShareItems(String shareId, String parentId);

    /** 获取分享简要信息（用于分享页展示，不需要登录） */
    SFileShareVo getShareInfo(String shareId);
}
