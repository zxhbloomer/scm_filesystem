package com.xinyirun.fs.core.service.fs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xinyirun.fs.bean.ao.result.DeleteResultAo;
import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.ao.result.UpdateResultAo;
import com.xinyirun.fs.bean.entity.fs.SFileTransferTaskEntity;
import com.xinyirun.fs.bean.vo.fs.SFileTransferTaskVo;
import com.xinyirun.fs.core.service.base.v1.IBaseService;

import java.util.List;
import java.util.Set;

public interface ISFileTransferTaskService extends IBaseService<SFileTransferTaskEntity> {

    IPage<SFileTransferTaskVo> selectPage(SFileTransferTaskVo searchCondition);

    /** 获取当前用户的传输任务列表（不分页） */
    List<SFileTransferTaskVo> selectByUserId(String userId);

    SFileTransferTaskVo selectByTaskId(String taskId);

    SFileTransferTaskVo selectCompletedByMd5(String fileMd5);

    List<SFileTransferTaskVo> selectActiveByUserId(String userId);

    InsertResultAo<Integer> insert(SFileTransferTaskVo vo);

    UpdateResultAo<Integer> update(SFileTransferTaskVo vo);

    DeleteResultAo<Integer> deleteByTaskIds(List<String> taskIds);

    /** 校验文件（秒传检测），返回是否秒传及相关信息 */
    SFileTransferTaskVo checkUpload(String taskId, String fileMd5, String userId);

    /** 保存分片到临时目录 */
    void saveChunk(String taskId, int chunkIndex, byte[] chunkData);

    /** 查询已上传的分片索引集合 */
    Set<Integer> getUploadedChunks(String taskId);

    /** 合并分片，写入 s_diskfile，返回 fileId */
    String mergeChunks(String taskId, String userId);

    /** 暂停任务 */
    void pauseTask(String taskId);

    /** 恢复任务 */
    void resumeTask(String taskId);

    /** 取消任务，清理临时分片 */
    void cancelTask(String taskId);

    /** 清空当前用户已完成/失败/取消的任务 */
    void clearCompletedByUserId(String userId);
}
