package com.xinyirun.fs.core.serviceimpl.fs;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinyirun.fs.bean.ao.result.DeleteResultAo;
import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.entity.fs.SFileShareEntity;
import com.xinyirun.fs.bean.entity.fs.SFileShareItemEntity;
import com.xinyirun.fs.bean.result.utils.v1.DeleteResultUtil;
import com.xinyirun.fs.bean.result.utils.v1.InsertResultUtil;
import com.xinyirun.fs.bean.vo.fs.SDiskfileVo;
import com.xinyirun.fs.bean.vo.fs.SFileShareVo;
import com.xinyirun.fs.common.utils.bean.BeanUtilsSupport;
import com.xinyirun.fs.core.mapper.fs.SDiskfileMapper;
import com.xinyirun.fs.core.mapper.fs.SFileShareItemMapper;
import com.xinyirun.fs.core.mapper.fs.SFileShareMapper;
import com.xinyirun.fs.core.service.fs.ISFileShareService;
import com.xinyirun.fs.core.serviceimpl.base.v1.BaseServiceImpl;
import com.xinyirun.fs.core.utils.mybatis.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SFileShareServiceImpl extends BaseServiceImpl<SFileShareMapper, SFileShareEntity>
        implements ISFileShareService {

    @Autowired
    private SFileShareMapper mapper;

    @Autowired
    private SFileShareItemMapper shareItemMapper;

    @Autowired
    private SDiskfileMapper diskfileMapper;

    @Override
    public IPage<SFileShareVo> selectPage(SFileShareVo searchCondition) {
        Page<SFileShareEntity> pageCondition = new Page<>(
                searchCondition.getPageCondition().getCurrent(),
                searchCondition.getPageCondition().getSize());
        PageUtil.setSort(pageCondition, searchCondition.getPageCondition().getSort());
        return mapper.selectPage(pageCondition, searchCondition);
    }

    @Override
    public SFileShareVo selectById_(String id) {
        return mapper.selectById_(id);
    }

    @Override
    public List<SFileShareVo> selectByUserId(String userId) {
        return mapper.selectByUserId(userId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public InsertResultAo<SFileShareVo> insert(SFileShareVo vo) {
        SFileShareEntity entity = (SFileShareEntity) BeanUtilsSupport.copyProperties(vo, SFileShareEntity.class);
        entity.setId(UUID.randomUUID().toString().replace("-", ""));
        entity.setView_count(0);
        entity.setDownload_count(0);

        // 处理有效期
        if (vo.getExpire_type() != null) {
            switch (vo.getExpire_type()) {
                case 1: entity.setExpire_time(java.time.LocalDateTime.now().plusDays(7)); break;
                case 2: entity.setExpire_time(java.time.LocalDateTime.now().plusDays(30)); break;
                case 3: break; // 自定义，expire_time 已由前端传入
                case 4: entity.setExpire_time(null); break; // 永久
            }
        }

        // 生成提取码
        if (Boolean.TRUE.equals(vo.getNeed_share_code())) {
            entity.setShare_code(generateShareCode());
        }

        mapper.insert(entity);

        // 保存分享文件关联
        if (vo.getFile_ids() != null && !vo.getFile_ids().isEmpty()) {
            for (String fileId : vo.getFile_ids()) {
                SFileShareItemEntity item = new SFileShareItemEntity();
                item.setShare_id(entity.getId());
                item.setFile_id(fileId);
                shareItemMapper.insert(item);
            }
        }

        // 构建返回 VO
        SFileShareVo result = (SFileShareVo) BeanUtilsSupport.copyProperties(entity, SFileShareVo.class);
        result.setIs_permanent(entity.getExpire_time() == null);
        result.setFile_count(vo.getFile_ids() != null ? vo.getFile_ids().size() : 0);
        result.setCreated_at(entity.getC_time());
        result.setHas_check_code(entity.getShare_code() != null && !entity.getShare_code().isEmpty());
        result.setIs_expire(false);
        return InsertResultUtil.OK(result);
    }

    private String generateShareCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder(4);
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < 4; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public DeleteResultAo<Integer> cancelByIds(List<String> ids) {
        return DeleteResultUtil.OK(mapper.deleteBatchIds(ids));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public DeleteResultAo<Integer> clearByUserId(String userId) {
        int result = mapper.delete(new LambdaQueryWrapper<SFileShareEntity>()
                .eq(SFileShareEntity::getUser_id, userId));
        return DeleteResultUtil.OK(result);
    }

    @Override
    public boolean verifyShareCode(String shareId, String code) {
        SFileShareEntity share = mapper.selectById(shareId);
        if (share == null) return false;
        if (share.getShare_code() == null || share.getShare_code().isEmpty()) return true;
        return share.getShare_code().equals(code);
    }

    @Override
    public List<SDiskfileVo> getShareItems(String shareId, String parentId) {
        // 获取分享关联的文件ID列表
        List<SFileShareItemEntity> items = shareItemMapper.selectList(
                new LambdaQueryWrapper<SFileShareItemEntity>()
                        .eq(SFileShareItemEntity::getShare_id, shareId));
        List<String> fileIds = items.stream()
                .map(SFileShareItemEntity::getFile_id)
                .collect(Collectors.toList());
        if (fileIds.isEmpty()) return List.of();

        // 如果有 parentId，查询该目录下的文件
        if (parentId != null && !parentId.isEmpty()) {
            return diskfileMapper.selectByParentIdAndFileIds(parentId, fileIds);
        }
        // 否则返回分享的根文件
        return diskfileMapper.selectByFileIds(fileIds);
    }

    @Override
    public SFileShareVo getShareInfo(String shareId) {
        return mapper.selectById_(shareId);
    }
}
