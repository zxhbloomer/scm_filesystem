package com.xinyirun.fs.api.controller.fs;

import com.xinyirun.fs.bean.ao.result.ApiJsonResultAo;
import com.xinyirun.fs.bean.result.utils.v1.ApiResultUtil;
import com.xinyirun.fs.bean.vo.fs.SFileTransferTaskVo;
import com.xinyirun.fs.common.annotations.SysApiLogAnnotion;
import com.xinyirun.fs.core.service.fs.ISFileTransferTaskService;
import com.xinyirun.fs.core.sse.SseConnectionManager;
import com.xinyirun.fs.framework.base.controller.v1.SystemBaseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 传输任务 Controller（上传/下载进度管理）
 */
@RestController
@RequestMapping("/api/v1/fs/transfer")
@Slf4j
@Tag(name = "传输任务管理")
public class FsTransferController extends SystemBaseController {

    @Autowired
    private ISFileTransferTaskService transferTaskService;

    @Autowired
    private SseConnectionManager sseConnectionManager;

    @Operation(summary = "建立SSE连接，接收实时传输事件")
    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(@RequestParam(required = false) String userId) {
        // 从 session 取 userId，忽略前端传入的参数，防止越权订阅他人事件
        String sessionUserId = getUserSession().getUser_info().getId().toString();
        log.info("User {} requesting SSE connection", sessionUserId);
        return sseConnectionManager.createConnection(sessionUserId);
    }

    @Operation(summary = "获取传输任务列表")
    @GetMapping("/files")
    public ResponseEntity<ApiJsonResultAo<List<SFileTransferTaskVo>>> getTransferFiles() {
        String userId = getUserSession().getUser_info().getId().toString();
        return ResponseEntity.ok().body(ApiResultUtil.OK(transferTaskService.selectByUserId(userId)));
    }

    @SysApiLogAnnotion("初始化上传任务")
    @Operation(summary = "初始化上传任务")
    @PostMapping("/init")
    public ResponseEntity<ApiJsonResultAo<String>> initUpload(@RequestBody SFileTransferTaskVo vo) {
        String userId = getUserSession().getUser_info().getId().toString();
        vo.setUser_id(userId);
        vo.setTask_type("upload");
        vo.setStatus("initialized");
        vo.setUploaded_chunks(0);
        vo.setTask_id(UUID.randomUUID().toString().replace("-", ""));
        // 提前生成 object_key：存储路径 = 日期目录/uuid.suffix
        String suffix = vo.getSuffix() != null ? vo.getSuffix()
                : (vo.getFile_name() != null && vo.getFile_name().contains(".")
                        ? vo.getFile_name().substring(vo.getFile_name().lastIndexOf('.') + 1) : "");
        String datePath = java.time.LocalDate.now().toString().replace("-", "/");
        String storedName = UUID.randomUUID().toString().replace("-", "") + (suffix.isEmpty() ? "" : "." + suffix);
        vo.setObject_key(datePath + "/" + storedName);
        vo.setStart_time(java.time.LocalDateTime.now());
        transferTaskService.insert(vo);
        return ResponseEntity.ok().body(ApiResultUtil.OK(vo.getTask_id()));
    }

    @SysApiLogAnnotion("校验文件（秒传检测）")
    @Operation(summary = "校验文件（秒传检测）")
    @PostMapping("/check")
    public ResponseEntity<ApiJsonResultAo<Map<String, Object>>> checkUpload(@RequestBody SFileTransferTaskVo vo) {
        String userId = getUserSession().getUser_info().getId().toString();
        SFileTransferTaskVo result = transferTaskService.checkUpload(vo.getTask_id(), vo.getFile_md5(), userId);
        Map<String, Object> data = new HashMap<>();
        data.put("isQuickUpload", "completed".equals(result.getStatus()));
        data.put("taskId", result.getTask_id());
        data.put("fileId", result.getFile_id());
        return ResponseEntity.ok().body(ApiResultUtil.OK(data));
    }

    @SysApiLogAnnotion("上传分片")
    @Operation(summary = "上传分片")
    @PostMapping("/chunk")
    public ResponseEntity<ApiJsonResultAo<String>> uploadChunk(
            @RequestParam("file") MultipartFile file,
            @RequestParam("taskId") String taskId,
            @RequestParam("chunkIndex") Integer chunkIndex,
            @RequestParam("chunkMd5") String chunkMd5) throws Exception {
        transferTaskService.saveChunk(taskId, chunkIndex, file.getBytes());
        return ResponseEntity.ok().body(ApiResultUtil.OK("分片接收成功"));
    }

    @Operation(summary = "查询已上传的分片")
    @GetMapping("/chunks/{taskId}")
    public ResponseEntity<ApiJsonResultAo<Set<Integer>>> getUploadedChunks(@PathVariable String taskId) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(transferTaskService.getUploadedChunks(taskId)));
    }

    @SysApiLogAnnotion("合并分片")
    @Operation(summary = "合并分片")
    @PostMapping("/merge/{taskId}")
    public ResponseEntity<ApiJsonResultAo<String>> mergeChunks(@PathVariable String taskId) {
        String userId = getUserSession().getUser_info().getId().toString();
        String fileId = transferTaskService.mergeChunks(taskId, userId);
        return ResponseEntity.ok().body(ApiResultUtil.OK(fileId));
    }

    @SysApiLogAnnotion("暂停上传任务")
    @Operation(summary = "暂停上传任务")
    @PostMapping("/pause/{taskId}")
    public ResponseEntity<ApiJsonResultAo<String>> pauseTask(@PathVariable String taskId) {
        transferTaskService.pauseTask(taskId);
        return ResponseEntity.ok().body(ApiResultUtil.OK("已暂停"));
    }

    @SysApiLogAnnotion("恢复上传任务")
    @Operation(summary = "恢复上传任务")
    @PostMapping("/resume/{taskId}")
    public ResponseEntity<ApiJsonResultAo<String>> resumeTask(@PathVariable String taskId) {
        transferTaskService.resumeTask(taskId);
        return ResponseEntity.ok().body(ApiResultUtil.OK("已恢复"));
    }

    @SysApiLogAnnotion("取消上传任务")
    @Operation(summary = "取消上传任务")
    @DeleteMapping("/cancel/{taskId}")
    public ResponseEntity<ApiJsonResultAo<String>> cancelTask(@PathVariable String taskId) {
        transferTaskService.cancelTask(taskId);
        return ResponseEntity.ok().body(ApiResultUtil.OK("已取消"));
    }

    @SysApiLogAnnotion("清空已完成传输任务")
    @Operation(summary = "清空已完成传输任务")
    @DeleteMapping("/clears")
    public ResponseEntity<ApiJsonResultAo<String>> clearCompletedTasks() {
        String userId = getUserSession().getUser_info().getId().toString();
        transferTaskService.clearCompletedByUserId(userId);
        return ResponseEntity.ok().body(ApiResultUtil.OK("已清空"));
    }
}
