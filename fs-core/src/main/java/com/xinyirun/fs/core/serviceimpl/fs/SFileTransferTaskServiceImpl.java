package com.xinyirun.fs.core.serviceimpl.fs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinyirun.fs.bean.ao.result.DeleteResultAo;
import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.ao.result.UpdateResultAo;
import com.xinyirun.fs.bean.entity.fs.SDiskfileEntity;
import com.xinyirun.fs.bean.entity.fs.SFileTransferTaskEntity;
import com.xinyirun.fs.bean.result.utils.v1.DeleteResultUtil;
import com.xinyirun.fs.bean.result.utils.v1.InsertResultUtil;
import com.xinyirun.fs.bean.result.utils.v1.UpdateResultUtil;
import com.xinyirun.fs.bean.vo.fs.SFileTransferTaskVo;
import com.xinyirun.fs.common.utils.bean.BeanUtilsSupport;
import com.xinyirun.fs.core.mapper.fs.SDiskfileMapper;
import com.xinyirun.fs.core.mapper.fs.SFileTransferTaskMapper;
import com.xinyirun.fs.core.service.fs.ISFileTransferTaskService;
import com.xinyirun.fs.core.serviceimpl.base.v1.BaseServiceImpl;
import com.xinyirun.fs.core.utils.mybatis.PageUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SFileTransferTaskServiceImpl extends BaseServiceImpl<SFileTransferTaskMapper, SFileTransferTaskEntity>
        implements ISFileTransferTaskService {

    @Autowired
    private SFileTransferTaskMapper mapper;

    @Autowired
    private SDiskfileMapper diskfileMapper;

    @Value("${fs.chunk.temp-dir:${java.io.tmpdir}/fs-chunks}")
    private String chunkTempDir;

    @Value("${fs.storage.data-dir:${java.io.tmpdir}/fs-data}")
    private String storageDataDir;

    // ==================== 基础查询 ====================

    @Override
    public IPage<SFileTransferTaskVo> selectPage(SFileTransferTaskVo searchCondition) {
        Page<SFileTransferTaskEntity> pageCondition = new Page<>(
                searchCondition.getPageCondition().getCurrent(),
                searchCondition.getPageCondition().getSize());
        PageUtil.setSort(pageCondition, searchCondition.getPageCondition().getSort());
        return mapper.selectPage(pageCondition, searchCondition);
    }

    @Override
    public List<SFileTransferTaskVo> selectByUserId(String userId) {
        return mapper.selectByUserId(userId);
    }

    @Override
    public SFileTransferTaskVo selectByTaskId(String taskId) {
        return mapper.selectByTaskId(taskId);
    }

    @Override
    public SFileTransferTaskVo selectCompletedByMd5(String fileMd5) {
        return mapper.selectCompletedByMd5(fileMd5);
    }

    @Override
    public List<SFileTransferTaskVo> selectActiveByUserId(String userId) {
        return mapper.selectActiveByUserId(userId);
    }

    // ==================== 基础 CRUD ====================

    @Transactional(rollbackFor = Exception.class)
    @Override
    public InsertResultAo<Integer> insert(SFileTransferTaskVo vo) {
        SFileTransferTaskEntity entity = (SFileTransferTaskEntity) BeanUtilsSupport.copyProperties(vo, SFileTransferTaskEntity.class);
        int rtn = mapper.insert(entity);
        vo.setId(entity.getId());
        return InsertResultUtil.OK(rtn);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public UpdateResultAo<Integer> update(SFileTransferTaskVo vo) {
        vo.setC_time(null);
        SFileTransferTaskEntity entity = (SFileTransferTaskEntity) BeanUtilsSupport.copyProperties(vo, SFileTransferTaskEntity.class);
        return UpdateResultUtil.OK(mapper.updateById(entity));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public DeleteResultAo<Integer> deleteByTaskIds(List<String> taskIds) {
        if (taskIds == null || taskIds.isEmpty()) {
            return DeleteResultUtil.OK(0);
        }
        return DeleteResultUtil.OK(mapper.deleteByTaskIds(taskIds));
    }

    // ==================== 分片上传 ====================

    @Override
    public SFileTransferTaskVo checkUpload(String taskId, String fileMd5, String userId) {
        // 检查是否有相同 MD5 的已完成任务（秒传）
        SFileTransferTaskVo existing = mapper.selectCompletedByMd5(fileMd5);
        if (existing != null) {
            // 秒传：查出原文件记录，新建一条 s_diskfile（新 fileid，复用 object_key）
            SFileTransferTaskEntity task = mapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SFileTransferTaskEntity>()
                            .eq(SFileTransferTaskEntity::getTask_id, taskId));

            // 查出原 s_diskfile 记录，获取 object_key 等信息
            SDiskfileEntity existingDiskfile = diskfileMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SDiskfileEntity>()
                            .eq(SDiskfileEntity::getFileid, existing.getFile_id()));

            String newFileId = UUID.randomUUID().toString().replace("-", "");

            if (existingDiskfile != null && task != null) {
                SDiskfileEntity newDiskfile = new SDiskfileEntity();
                newDiskfile.setFileid(newFileId);
                newDiskfile.setObject_key(existingDiskfile.getObject_key());
                newDiskfile.setFile_name(task.getFile_name());
                newDiskfile.setDisplay_name(task.getFile_name());
                newDiskfile.setOriginal_name(task.getFile_name());
                newDiskfile.setFile_ext(existingDiskfile.getFile_ext());
                newDiskfile.setMime_type(existingDiskfile.getMime_type());
                newDiskfile.setFile_size(existingDiskfile.getFile_size());
                newDiskfile.setContent_md5(fileMd5);
                newDiskfile.setUser_id(userId);
                newDiskfile.setParent_id(task.getParent_id());
                newDiskfile.setIs_dir(false);
                newDiskfile.setIs_deleted(false);
                newDiskfile.setUpload_date(LocalDateTime.now());
                diskfileMapper.insert(newDiskfile);
            }

            if (task != null) {
                task.setFile_md5(fileMd5);
                task.setFile_id(newFileId);
                task.setStatus("completed");
                task.setComplete_time(LocalDateTime.now());
                mapper.updateById(task);
            }
            SFileTransferTaskVo result = new SFileTransferTaskVo();
            result.setTask_id(taskId);
            result.setFile_id(newFileId);
            result.setStatus("completed");
            log.info("秒传成功: taskId={}, newFileId={}", taskId, newFileId);
            return result;
        }
        // 非秒传，更新 MD5，状态改为 uploading
        SFileTransferTaskEntity task = mapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SFileTransferTaskEntity>()
                        .eq(SFileTransferTaskEntity::getTask_id, taskId));
        if (task != null) {
            task.setFile_md5(fileMd5);
            task.setStatus("uploading");
            mapper.updateById(task);
        }
        return mapper.selectByTaskId(taskId);
    }

    @Override
    public void saveChunk(String taskId, int chunkIndex, byte[] chunkData) {
        Path dir = Paths.get(chunkTempDir, taskId);
        try {
            Files.createDirectories(dir);
            Path chunkFile = dir.resolve(String.valueOf(chunkIndex));
            Files.write(chunkFile, chunkData, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            // 原子递增已上传分片数
            mapper.incrementUploadedChunks(taskId);
        } catch (IOException e) {
            throw new RuntimeException("保存分片失败: taskId=" + taskId + ", chunkIndex=" + chunkIndex, e);
        }
        // 检查是否所有分片都已上传，自动触发合并
        checkAndAutoMerge(taskId);
    }

    private void checkAndAutoMerge(String taskId) {
        try {
            SFileTransferTaskVo task = mapper.selectByTaskId(taskId);
            if (task == null) return;
            if (!"uploading".equals(task.getStatus())) return;

            Integer uploadedChunks = task.getUploaded_chunks();
            Integer totalChunks = task.getTotal_chunks();
            if (uploadedChunks == null || totalChunks == null || totalChunks == 0) return;

            if (uploadedChunks.equals(totalChunks)) {
                log.info("所有分片上传完成，触发自动合并: taskId={}, chunks={}/{}", taskId, uploadedChunks, totalChunks);
                String userId = task.getUser_id();
                // 更新状态为 merging，防止重复触发
                updateStatus(taskId, "merging");
                try {
                    mergeChunks(taskId, userId);
                } catch (Exception e) {
                    log.error("自动合并失败: taskId={}", taskId, e);
                    updateStatus(taskId, "failed");
                }
            }
        } catch (Exception e) {
            log.error("检查自动合并失败: taskId={}", taskId, e);
        }
    }

    @Override
    public Set<Integer> getUploadedChunks(String taskId) {
        Path dir = Paths.get(chunkTempDir, taskId);
        if (!Files.exists(dir)) {
            return Collections.emptySet();
        }
        try {
            return Files.list(dir)
                    .map(p -> {
                        try { return Integer.parseInt(p.getFileName().toString()); }
                        catch (NumberFormatException e) { return -1; }
                    })
                    .filter(i -> i >= 0)
                    .collect(Collectors.toSet());
        } catch (IOException e) {
            log.warn("读取分片目录失败: {}", dir, e);
            return Collections.emptySet();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String mergeChunks(String taskId, String userId) {
        SFileTransferTaskVo taskVo = mapper.selectByTaskId(taskId);
        if (taskVo == null) {
            throw new RuntimeException("任务不存在: " + taskId);
        }

        Path dir = Paths.get(chunkTempDir, taskId);
        int totalChunks = taskVo.getTotal_chunks() != null ? taskVo.getTotal_chunks() : 0;

        // 合并分片到临时文件，再移到正式存储目录
        String fileId = UUID.randomUUID().toString().replace("-", "");
        String suffix = taskVo.getSuffix() != null ? taskVo.getSuffix() : "";
        String storedFileName = fileId + (suffix.isEmpty() ? "" : "." + suffix);

        // 正式存储路径（按日期分目录）
        String datePath = java.time.LocalDate.now().toString().replace("-", "/");
        Path storageDir = Paths.get(storageDataDir, datePath);
        Path finalFile = storageDir.resolve(storedFileName);

        try {
            Files.createDirectories(storageDir);
            // 先合并到临时文件
            Path tempMerged = Paths.get(chunkTempDir, storedFileName + ".tmp");
            try (OutputStream out = Files.newOutputStream(tempMerged, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                for (int i = 0; i < totalChunks; i++) {
                    Path chunk = dir.resolve(String.valueOf(i));
                    if (!Files.exists(chunk)) {
                        throw new RuntimeException("分片缺失: chunkIndex=" + i);
                    }
                    Files.copy(chunk, out);
                }
            }
            // 移动到正式目录
            Files.move(tempMerged, finalFile, StandardCopyOption.REPLACE_EXISTING);

            // 写入 s_diskfile（使用正式存储路径）
            SDiskfileEntity diskfile = new SDiskfileEntity();
            diskfile.setFileid(fileId);
            diskfile.setObject_key(finalFile.toString());
            diskfile.setFile_name(taskVo.getFile_name());
            diskfile.setDisplay_name(taskVo.getFile_name());
            diskfile.setOriginal_name(taskVo.getFile_name());
            diskfile.setFile_ext(suffix);
            diskfile.setMime_type(taskVo.getMime_type());
            diskfile.setFile_size(taskVo.getFile_size() != null ? BigDecimal.valueOf(taskVo.getFile_size()) : BigDecimal.ZERO);
            diskfile.setContent_md5(taskVo.getFile_md5());
            diskfile.setUser_id(userId);
            diskfile.setParent_id(taskVo.getParent_id());
            diskfile.setIs_dir(false);
            diskfile.setIs_deleted(false);
            diskfile.setUpload_date(LocalDateTime.now());
            diskfileMapper.insert(diskfile);

            // 更新任务状态为 completed
            SFileTransferTaskEntity task = mapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SFileTransferTaskEntity>()
                            .eq(SFileTransferTaskEntity::getTask_id, taskId));
            if (task != null) {
                task.setFile_id(fileId);
                task.setStatus("completed");
                task.setComplete_time(LocalDateTime.now());
                task.setUploaded_chunks(totalChunks);
                task.setUploaded_size(taskVo.getFile_size());
                mapper.updateById(task);
            }

            // 清理分片临时目录
            deleteChunkDir(dir);

            return fileId;
        } catch (IOException e) {
            throw new RuntimeException("合并分片失败: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pauseTask(String taskId) {
        updateStatus(taskId, "paused");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resumeTask(String taskId) {
        updateStatus(taskId, "uploading");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelTask(String taskId) {
        updateStatus(taskId, "cancelled");
        deleteChunkDir(Paths.get(chunkTempDir, taskId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearCompletedByUserId(String userId) {
        mapper.deleteCompletedByUserId(userId);
    }

    // ==================== 私有方法 ====================

    private void updateStatus(String taskId, String status) {
        SFileTransferTaskEntity task = mapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SFileTransferTaskEntity>()
                        .eq(SFileTransferTaskEntity::getTask_id, taskId));
        if (task != null) {
            task.setStatus(status);
            mapper.updateById(task);
        }
    }

    private void deleteChunkDir(Path dir) {
        if (!Files.exists(dir)) return;
        try {
            Files.walk(dir)
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        } catch (IOException e) {
            log.warn("清理分片目录失败: {}", dir, e);
        }
    }
}
