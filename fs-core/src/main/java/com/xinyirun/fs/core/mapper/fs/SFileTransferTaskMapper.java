package com.xinyirun.fs.core.mapper.fs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinyirun.fs.bean.entity.fs.SFileTransferTaskEntity;
import com.xinyirun.fs.bean.vo.fs.SFileTransferTaskVo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SFileTransferTaskMapper extends BaseMapper<SFileTransferTaskEntity> {

    String common_select =
        "  SELECT t.* FROM s_file_transfer_task t WHERE true ";

    @Select(common_select
        + "  AND t.user_id = #{p1.user_id, jdbcType=VARCHAR} "
        + "  AND (t.task_type = #{p1.task_type, jdbcType=VARCHAR} "
        + "       OR #{p1.task_type, jdbcType=VARCHAR} IS NULL) "
        + "  AND (t.status = #{p1.status, jdbcType=VARCHAR} "
        + "       OR #{p1.status, jdbcType=VARCHAR} IS NULL) "
        + "  ORDER BY t.c_time DESC ")
    IPage<SFileTransferTaskVo> selectPage(Page page, @Param("p1") SFileTransferTaskVo searchCondition);

    @Select(common_select
        + "  AND t.task_id = #{p1, jdbcType=VARCHAR} ")
    SFileTransferTaskVo selectByTaskId(@Param("p1") String taskId);

    @Select(common_select
        + "  AND t.file_md5 = #{p1, jdbcType=VARCHAR} AND t.status = 'completed' LIMIT 1 ")
    SFileTransferTaskVo selectCompletedByMd5(@Param("p1") String fileMd5);

    @Select(common_select
        + "  AND t.user_id = #{p1, jdbcType=VARCHAR} "
        + "  AND t.status IN ('uploading', 'paused') ORDER BY t.c_time DESC ")
    List<SFileTransferTaskVo> selectActiveByUserId(@Param("p1") String userId);

    @Select(common_select
        + "  AND t.user_id = #{p1, jdbcType=VARCHAR} ORDER BY t.c_time DESC ")
    List<SFileTransferTaskVo> selectByUserId(@Param("p1") String userId);

    /** 按 task_id 批量删除，避免 N+1 查询 */
    @Delete("<script>DELETE FROM s_file_transfer_task WHERE task_id IN "
        + "<foreach collection='p1' item='item' open='(' separator=',' close=')'>#{item}</foreach>"
        + "</script>")
    int deleteByTaskIds(@Param("p1") List<String> taskIds);

    /** 清空指定用户已完成/失败/取消的任务 */
    @Delete("DELETE FROM s_file_transfer_task WHERE user_id = #{p1} AND status IN ('completed','failed','cancelled')")
    int deleteCompletedByUserId(@Param("p1") String userId);

    /** 原子递增已上传分片数（避免并发竞态） */
    @Update("UPDATE s_file_transfer_task SET uploaded_chunks = uploaded_chunks + 1, u_time = NOW() WHERE task_id = #{p1}")
    int incrementUploadedChunks(@Param("p1") String taskId);
}
