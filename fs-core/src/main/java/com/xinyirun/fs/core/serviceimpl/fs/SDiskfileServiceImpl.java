package com.xinyirun.fs.core.serviceimpl.fs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinyirun.fs.bean.ao.result.DeleteResultAo;
import com.xinyirun.fs.bean.ao.result.UpdateResultAo;
import com.xinyirun.fs.bean.entity.fs.SDiskfileEntity;
import com.xinyirun.fs.bean.entity.fs.SFileFavoriteEntity;
import com.xinyirun.fs.bean.result.utils.v1.DeleteResultUtil;
import com.xinyirun.fs.bean.result.utils.v1.UpdateResultUtil;
import com.xinyirun.fs.bean.vo.fs.FsHomeUsedBytesVo;
import com.xinyirun.fs.bean.vo.fs.FsHomeVo;
import com.xinyirun.fs.bean.vo.fs.SFileFavoriteVo;
import com.xinyirun.fs.bean.vo.fs.SDiskfileVo;
import com.xinyirun.fs.common.utils.LocalDateTimeUtils;
import com.xinyirun.fs.common.utils.UuidUtil;
import com.xinyirun.fs.common.utils.bean.BeanUtilsSupport;
import com.xinyirun.fs.core.mapper.fs.SDiskfileMapper;
import com.xinyirun.fs.core.mapper.fs.SFileFavoriteMapper;
import com.xinyirun.fs.core.mapper.fs.SFileShareMapper;
import com.xinyirun.fs.core.service.fs.ISDiskfileService;
import com.xinyirun.fs.core.serviceimpl.base.v1.BaseServiceImpl;
import com.xinyirun.fs.bean.vo.common.condition.PageCondition;
import com.xinyirun.fs.core.utils.mybatis.PageUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class SDiskfileServiceImpl extends BaseServiceImpl<SDiskfileMapper, SDiskfileEntity> implements ISDiskfileService {

    @Autowired
    private SDiskfileMapper mapper;

    @Autowired
    private SFileFavoriteMapper fileFavoriteMapper;

    @Autowired
    private SFileShareMapper fileShareMapper;

    // ==================== 文件管理方法 ====================

    @Override
    public SDiskfileVo selectByFileid(String fileid) {
        return mapper.selectByFileid(fileid);
    }

    @Override
    public IPage<SDiskfileVo> selectPage(SDiskfileVo searchCondition) {
        if (searchCondition.getPageCondition() == null) {
            PageCondition pc = new PageCondition();
            pc.setCurrent(1);
            pc.setSize(50);
            searchCondition.setPageCondition(pc);
        }
        Page<SDiskfileEntity> pageCondition = new Page<>(
                searchCondition.getPageCondition().getCurrent(),
                searchCondition.getPageCondition().getSize());
        PageUtil.setSort(pageCondition, searchCondition.getPageCondition().getSort());
        return mapper.selectPage(pageCondition, searchCondition);
    }

    @Override
    public List<SDiskfileVo> selectDirs(String userId, String parentId) {
        return mapper.selectDirs(userId, parentId);
    }

    @Override
    public List<SDiskfileVo> selectDirectoryPath(String dirId) {
        List<SDiskfileVo> path = new ArrayList<>();
        String currentId = dirId;
        while (currentId != null) {
            SDiskfileVo vo = mapper.selectByFileid(currentId);
            if (vo == null) break;
            path.add(0, vo);
            currentId = vo.getParent_id();
        }
        return path;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SDiskfileVo createDirectory(SDiskfileVo vo) {
        SDiskfileEntity entity = new SDiskfileEntity();
        entity.setFileid(UuidUtil.randomUUID());
        entity.setFile_name(vo.getDisplay_name());
        entity.setDisplay_name(vo.getDisplay_name());
        entity.setOriginal_name(vo.getDisplay_name());
        entity.setIs_dir(true);
        entity.setParent_id(vo.getParent_id());
        entity.setUser_id(vo.getUser_id());
        entity.setUpload_date(LocalDateTime.now());
        entity.setIs_deleted(false);
        mapper.insert(entity);
        return (SDiskfileVo) BeanUtilsSupport.copyProperties(entity, SDiskfileVo.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateResultAo<Integer> rename(SDiskfileVo vo) {
        SDiskfileVo existing = mapper.selectByFileid(vo.getFileid());
        if (existing == null) {
            return UpdateResultUtil.OK(0);
        }
        return UpdateResultUtil.OK(mapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<SDiskfileEntity>()
                        .eq(SDiskfileEntity::getId, existing.getId())
                        .set(SDiskfileEntity::getDisplay_name, vo.getDisplay_name())));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateResultAo<Integer> move(SDiskfileVo vo) {
        int total = 0;
        if (vo.getFileIds() != null) {
            for (String fileId : vo.getFileIds()) {
                SDiskfileVo existing = mapper.selectByFileid(fileId);
                if (existing != null) {
                    SDiskfileEntity entity = new SDiskfileEntity();
                    entity.setId(existing.getId());
                    entity.setParent_id(vo.getParent_id());
                    total += mapper.updateById(entity);
                }
            }
        }
        return UpdateResultUtil.OK(total);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateResultAo<Integer> softDelete(List<String> fileIds) {
        int total = 0;
        for (String fileId : fileIds) {
            SDiskfileVo existing = mapper.selectByFileid(fileId);
            if (existing != null) {
                SDiskfileEntity entity = new SDiskfileEntity();
                entity.setId(existing.getId());
                entity.setIs_deleted(true);
                entity.setDeleted_time(LocalDateTime.now());
                total += mapper.updateById(entity);
            }
        }
        return UpdateResultUtil.OK(total);
    }

    // ==================== 回收站方法 ====================

    @Override
    public IPage<SDiskfileVo> selectRecyclePage(SDiskfileVo searchCondition) {
        if (searchCondition.getPageCondition() == null) {
            PageCondition pc = new PageCondition();
            pc.setCurrent(1);
            pc.setSize(50);
            searchCondition.setPageCondition(pc);
        }
        Page<SDiskfileEntity> pageCondition = new Page<>(
                searchCondition.getPageCondition().getCurrent(),
                searchCondition.getPageCondition().getSize());
        PageUtil.setSort(pageCondition, searchCondition.getPageCondition().getSort());
        return mapper.selectRecyclePage(pageCondition, searchCondition);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateResultAo<Integer> restoreFromRecycle(List<String> fileIds) {
        int total = 0;
        for (String fileId : fileIds) {
            SDiskfileVo existing = mapper.selectByFileid(fileId);
            if (existing != null) {
                SDiskfileEntity entity = new SDiskfileEntity();
                entity.setId(existing.getId());
                entity.setIs_deleted(false);
                entity.setDeleted_time(null);
                total += mapper.updateById(entity);
            }
        }
        return UpdateResultUtil.OK(total);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeleteResultAo<Integer> permanentlyDelete(List<String> fileIds) {
        int total = 0;
        for (String fileId : fileIds) {
            SDiskfileVo existing = mapper.selectByFileid(fileId);
            if (existing != null) {
                total += mapper.deleteById(existing.getId());
            }
        }
        return DeleteResultUtil.OK(total);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeleteResultAo<Integer> clearRecycle(String userId) {
        int result = mapper.deleteRecycleByUserId(userId);
        return DeleteResultUtil.OK(result);
    }

    // ==================== 收藏方法 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<SFileFavoriteVo> addFavorites(String userId, List<String> fileIds) {
        for (String fileId : fileIds) {
            SFileFavoriteVo existing = fileFavoriteMapper.selectByUserAndFile(userId, fileId);
            if (existing == null) {
                SFileFavoriteEntity entity = new SFileFavoriteEntity();
                entity.setUser_id(userId);
                entity.setFile_id(fileId);
                fileFavoriteMapper.insert(entity);
            }
        }
        return fileFavoriteMapper.selectByUserId(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateResultAo<Integer> removeFavorites(String userId, List<String> fileIds) {
        int total = 0;
        for (String fileId : fileIds) {
            total += fileFavoriteMapper.deleteByUserAndFile(userId, fileId);
        }
        return UpdateResultUtil.OK(total);
    }

    // ==================== 首页统计 ====================

    @Override
    public FsHomeVo getHomeInfo(String userId, Integer unit, Integer dateType) {
        FsHomeVo vo = new FsHomeVo();
        vo.setFileCount(mapper.countFiles(userId));
        vo.setDirCount(mapper.countDirs(userId));
        vo.setShareCount(fileShareMapper.countByUserId(userId));
        vo.setRecentFiles(mapper.selectRecentFiles(userId));

        Long rawBytes = mapper.sumUsedStorage(userId);
        vo.setUsedStorage(formatBytes(rawBytes, unit));
        vo.setUnit(unitLabel(unit));
        vo.setUsedBytes(buildUsedBytesTimeSeries(userId, unit, dateType));
        return vo;
    }

    private List<FsHomeUsedBytesVo> buildUsedBytesTimeSeries(String userId, Integer unit, Integer dateType) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endTime = now.with(LocalTime.MAX);
        LocalDateTime startTime = calcStartTime(dateType, now);

        List<SDiskfileVo> files = mapper.selectFilesInRange(userId, startTime, endTime);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        Map<String, Long> dateMap = files.stream()
                .filter(f -> f.getUpload_date() != null && f.getFile_size() != null)
                .collect(Collectors.groupingBy(
                        f -> f.getUpload_date().format(fmt),
                        Collectors.summingLong(f -> f.getFile_size().longValue())));

        long days = ChronoUnit.DAYS.between(startTime.toLocalDate(), endTime.toLocalDate());
        List<FsHomeUsedBytesVo> result = new ArrayList<>();
        for (int i = 0; i <= days; i++) {
            String day = startTime.plusDays(i).format(fmt);
            FsHomeUsedBytesVo point = new FsHomeUsedBytesVo();
            point.setDate(day);
            point.setUsedBytes(formatBytes(dateMap.getOrDefault(day, 0L), unit));
            result.add(point);
        }
        return result;
    }

    private LocalDateTime calcStartTime(Integer dateType, LocalDateTime now) {
        if (dateType == null) return now.minusDays(30).with(LocalTime.MIN);
        return switch (dateType) {
            case 0 -> now.minusMonths(3).with(LocalTime.MIN);
            case 2 -> now.minusDays(7).with(LocalTime.MIN);
            default -> now.minusDays(30).with(LocalTime.MIN);
        };
    }

    private double formatBytes(Long rawBytes, Integer unit) {
        if (rawBytes == null || rawBytes == 0L) return 0.0;
        int power = (unit == null) ? 2 : switch (unit) { case 1 -> 1; case 2 -> 2; case 3 -> 3; default -> 2; };
        return BigDecimal.valueOf(rawBytes)
                .divide(BigDecimal.valueOf(Math.pow(1024, power)), 6, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private String unitLabel(Integer unit) {
        if (unit == null) return "MB";
        return switch (unit) { case 1 -> "KB"; case 3 -> "GB"; default -> "MB"; };
    }

}
