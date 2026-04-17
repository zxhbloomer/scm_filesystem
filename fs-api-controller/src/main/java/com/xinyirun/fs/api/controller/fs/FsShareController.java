package com.xinyirun.fs.api.controller.fs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xinyirun.fs.bean.ao.result.ApiJsonResultAo;
import com.xinyirun.fs.bean.result.utils.v1.ApiResultUtil;
import com.xinyirun.fs.bean.vo.fs.SDiskfileVo;
import com.xinyirun.fs.bean.vo.fs.SFileShareAccessRecordVo;
import com.xinyirun.fs.bean.vo.fs.SFileShareVo;
import com.xinyirun.fs.bean.vo.common.condition.PageCondition;
import com.xinyirun.fs.common.annotations.SysApiLogAnnotion;
import com.xinyirun.fs.core.mapper.fs.SDiskfileMapper;
import com.xinyirun.fs.core.service.fs.ISFileShareAccessRecordService;
import com.xinyirun.fs.core.service.fs.ISFileShareService;
import com.xinyirun.fs.framework.base.controller.v1.SystemBaseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 文件分享 Controller
 */
@RestController
@RequestMapping("/api/v1/fs/share")
@Slf4j
@Tag(name = "文件分享")
public class FsShareController extends SystemBaseController {

    @Autowired
    private ISFileShareService fileShareService;

    @Autowired
    private ISFileShareAccessRecordService accessRecordService;

    @Autowired
    private SDiskfileMapper diskfileMapper;

    @SysApiLogAnnotion("获取我的分享列表")
    @Operation(summary = "获取我的分享列表（分页）")
    @GetMapping("/pages")
    public ResponseEntity<ApiJsonResultAo<IPage<SFileShareVo>>> getPages(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "1") long page,
            @RequestParam(required = false, defaultValue = "20") long pageSize) {
        String userId = getUserSession().getUser_info().getId().toString();
        SFileShareVo searchCondition = new SFileShareVo();
        searchCondition.setUser_id(userId);
        searchCondition.setShare_name(keyword);
        PageCondition pageCondition = new PageCondition();
        pageCondition.setCurrent(page);
        pageCondition.setSize(pageSize);
        searchCondition.setPageCondition(pageCondition);
        return ResponseEntity.ok().body(ApiResultUtil.OK(fileShareService.selectPage(searchCondition)));
    }

    @SysApiLogAnnotion("获取分享详情")
    @Operation(summary = "获取分享详情")
    @GetMapping("/{shareId}")
    public ResponseEntity<ApiJsonResultAo<SFileShareVo>> getDetail(@PathVariable String shareId) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(fileShareService.selectById_(shareId)));
    }

    @Operation(summary = "获取分享简要信息（分享页展示）")
    @GetMapping("/{shareId}/info")
    public ResponseEntity<ApiJsonResultAo<SFileShareVo>> getShareInfo(@PathVariable String shareId) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(fileShareService.getShareInfo(shareId)));
    }

    @SysApiLogAnnotion("获取分享访问记录")
    @Operation(summary = "获取分享访问记录")
    @GetMapping("/{shareId}/access/records")
    public ResponseEntity<ApiJsonResultAo<List<SFileShareAccessRecordVo>>> getAccessRecords(
            @PathVariable String shareId) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(accessRecordService.selectByShareId(shareId)));
    }

    @Operation(summary = "获取分享内文件列表")
    @GetMapping("/{shareId}/items")
    public ResponseEntity<ApiJsonResultAo<List<SDiskfileVo>>> getShareItems(
            @PathVariable String shareId,
            @RequestParam(required = false) String parentId) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(fileShareService.getShareItems(shareId, parentId)));
    }

    @SysApiLogAnnotion("创建分享")
    @Operation(summary = "创建分享")
    @PostMapping("/create")
    public ResponseEntity<ApiJsonResultAo<SFileShareVo>> createShare(@RequestBody SFileShareVo vo) {
        String userId = getUserSession().getUser_info().getId().toString();
        vo.setUser_id(userId);
        if (vo.getShare_name() == null || vo.getShare_name().isBlank()) {
            vo.setShare_name("我的分享");
        }
        return ResponseEntity.ok().body(ApiResultUtil.OK(fileShareService.insert(vo).getData()));
    }

    @SysApiLogAnnotion("取消分享")
    @Operation(summary = "取消分享")
    @DeleteMapping("/cancels")
    public ResponseEntity<ApiJsonResultAo<Integer>> cancelShares(@RequestBody List<String> ids) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(fileShareService.cancelByIds(ids).getData()));
    }

    @SysApiLogAnnotion("清空全部分享")
    @Operation(summary = "清空当前用户全部分享")
    @DeleteMapping("/clears")
    public ResponseEntity<ApiJsonResultAo<Integer>> clearAllShares() {
        String userId = getUserSession().getUser_info().getId().toString();
        return ResponseEntity.ok().body(ApiResultUtil.OK(fileShareService.clearByUserId(userId).getData()));
    }

    @Operation(summary = "验证分享提取码")
    @PostMapping("/verify/code")
    public ResponseEntity<ApiJsonResultAo<Boolean>> verifyShareCode(@RequestBody Map<String, String> body) {
        String shareId = body.get("shareId");
        String code = body.get("code");
        return ResponseEntity.ok().body(ApiResultUtil.OK(fileShareService.verifyShareCode(shareId, code)));
    }

    @Operation(summary = "下载分享内文件")
    @GetMapping("/{shareId}/download/{fileId}")
    public ResponseEntity<?> downloadShareFile(
            @PathVariable String shareId,
            @PathVariable String fileId) throws IOException {
        SDiskfileVo diskfile = diskfileMapper.selectByFileid(fileId);
        if (diskfile == null || diskfile.getObject_key() == null) {
            return ResponseEntity.notFound().build();
        }
        File file = new File(diskfile.getObject_key());
        if (!file.exists() || !file.isFile()) {
            return ResponseEntity.notFound().build();
        }
        String displayName = diskfile.getDisplay_name() != null ? diskfile.getDisplay_name() : file.getName();
        String encodedName = URLEncoder.encode(displayName, StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(file.length())
                .body(new InputStreamResource(new FileInputStream(file)));
    }
}
