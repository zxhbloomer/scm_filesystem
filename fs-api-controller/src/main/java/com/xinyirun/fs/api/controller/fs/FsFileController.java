package com.xinyirun.fs.api.controller.fs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xinyirun.fs.bean.ao.result.ApiJsonResultAo;
import com.xinyirun.fs.bean.result.utils.v1.ApiResultUtil;
import com.xinyirun.fs.bean.vo.common.condition.PageCondition;
import com.xinyirun.fs.bean.vo.fs.SFileFavoriteVo;
import com.xinyirun.fs.bean.vo.fs.SDiskfileVo;
import com.xinyirun.fs.common.annotations.SysApiLogAnnotion;
import com.xinyirun.fs.core.service.fs.ISFileFavoriteService;
import com.xinyirun.fs.core.service.fs.ISDiskfileService;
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

/**
 * 文件管理 Controller（列表、目录、重命名、移动、删除、收藏）
 */
@RestController
@RequestMapping("/api/v1/fs/file")
@Slf4j
@Tag(name = "文件管理")
public class FsFileController extends SystemBaseController {

    @Autowired
    private ISDiskfileService diskfileService;

    @Autowired
    private ISFileFavoriteService fileFavoriteService;

    @SysApiLogAnnotion("查询文件列表")
    @Operation(summary = "查询文件列表（分页）")
    @GetMapping("/list")
    public ResponseEntity<ApiJsonResultAo<IPage<SDiskfileVo>>> listGet(
            @RequestParam(required = false) String parentId,
            @RequestParam(required = false) Boolean isDir,
            @RequestParam(required = false) Boolean isFavorite,
            @RequestParam(required = false, defaultValue = "1") long current,
            @RequestParam(required = false, defaultValue = "50") long size) {
        String userId = getUserSession().getUser_info().getId().toString();
        SDiskfileVo searchCondition = new SDiskfileVo();
        searchCondition.setUser_id(userId);
        searchCondition.setParent_id(parentId);
        searchCondition.setIs_dir(isDir);
        searchCondition.setIs_favorite(isFavorite);
        PageCondition page = new PageCondition();
        page.setCurrent(current);
        page.setSize(size);
        searchCondition.setPageCondition(page);
        return ResponseEntity.ok().body(ApiResultUtil.OK(diskfileService.selectPage(searchCondition)));
    }

    @Operation(summary = "获取文件详情")
    @GetMapping("/{fileId}")
    public ResponseEntity<ApiJsonResultAo<SDiskfileVo>> getFileDetail(@PathVariable String fileId) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(diskfileService.selectByFileid(fileId)));
    }

    @Operation(summary = "获取文件访问URL")
    @GetMapping("/url/{fileId}")
    public ResponseEntity<ApiJsonResultAo<String>> getFileUrl(
            @PathVariable String fileId,
            @RequestParam(required = false, defaultValue = "180") Integer expireSeconds) {
        SDiskfileVo file = diskfileService.selectByFileid(fileId);
        if (file == null) {
            return ResponseEntity.notFound().build();
        }
        String url = file.getObject_key();
        return ResponseEntity.ok().body(ApiResultUtil.OK(url));
    }

    @SysApiLogAnnotion("查询文件列表")
    @Operation(summary = "查询文件列表（分页）")
    @PostMapping("/list")
    public ResponseEntity<ApiJsonResultAo<IPage<SDiskfileVo>>> list(
            @RequestBody(required = false) SDiskfileVo searchCondition) {
        if (searchCondition == null) searchCondition = new SDiskfileVo();
        String userId = getUserSession().getUser_info().getId().toString();
        searchCondition.setUser_id(userId);
        return ResponseEntity.ok().body(ApiResultUtil.OK(diskfileService.selectPage(searchCondition)));
    }

    @SysApiLogAnnotion("查询目录列表")
    @Operation(summary = "查询目录列表")
    @GetMapping("/dirs")
    public ResponseEntity<ApiJsonResultAo<List<SDiskfileVo>>> getDirs(
            @RequestParam(required = false) String parentId) {
        String userId = getUserSession().getUser_info().getId().toString();
        return ResponseEntity.ok().body(ApiResultUtil.OK(diskfileService.selectDirs(userId, parentId)));
    }

    @SysApiLogAnnotion("获取目录层级路径")
    @Operation(summary = "获取目录层级路径（面包屑）")
    @GetMapping("/directory/{dirId}/path")
    public ResponseEntity<ApiJsonResultAo<List<SDiskfileVo>>> getDirectoryPath(
            @PathVariable String dirId) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(diskfileService.selectDirectoryPath(dirId)));
    }

    @SysApiLogAnnotion("创建目录")
    @Operation(summary = "创建目录")
    @PostMapping("/directory")
    public ResponseEntity<ApiJsonResultAo<SDiskfileVo>> createDirectory(
            @RequestBody SDiskfileVo vo) {
        String userId = getUserSession().getUser_info().getId().toString();
        vo.setUser_id(userId);
        vo.setIs_dir(true);
        return ResponseEntity.ok().body(ApiResultUtil.OK(diskfileService.createDirectory(vo)));
    }

    @SysApiLogAnnotion("文件重命名")
    @Operation(summary = "文件重命名")
    @PutMapping("/{fileId}/rename")
    public ResponseEntity<ApiJsonResultAo<Integer>> renameFile(
            @PathVariable String fileId, @RequestBody SDiskfileVo vo) {
        vo.setFileid(fileId);
        return ResponseEntity.ok().body(ApiResultUtil.OK(diskfileService.rename(vo).getData()));
    }

    @SysApiLogAnnotion("文件移动")
    @Operation(summary = "文件移动")
    @PutMapping("/moves")
    public ResponseEntity<ApiJsonResultAo<Integer>> moveFiles(
            @RequestBody SDiskfileVo vo) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(diskfileService.move(vo).getData()));
    }

    @SysApiLogAnnotion("移入回收站")
    @Operation(summary = "移入回收站（软删除）")
    @DeleteMapping
    public ResponseEntity<ApiJsonResultAo<Integer>> deleteFiles(
            @RequestBody List<String> fileIds) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(diskfileService.softDelete(fileIds).getData()));
    }

    @SysApiLogAnnotion("收藏文件")
    @Operation(summary = "收藏文件")
    @PostMapping("/favorites")
    public ResponseEntity<ApiJsonResultAo<List<SFileFavoriteVo>>> favoritesFile(
            @RequestBody List<String> fileIds) {
        String userId = getUserSession().getUser_info().getId().toString();
        return ResponseEntity.ok().body(ApiResultUtil.OK(diskfileService.addFavorites(userId, fileIds)));
    }

    @SysApiLogAnnotion("取消收藏文件")
    @Operation(summary = "取消收藏文件")
    @DeleteMapping("/favorites")
    public ResponseEntity<ApiJsonResultAo<Integer>> unFavoritesFile(
            @RequestBody List<String> fileIds) {
        String userId = getUserSession().getUser_info().getId().toString();
        return ResponseEntity.ok().body(ApiResultUtil.OK(diskfileService.removeFavorites(userId, fileIds).getData()));
    }

    @SysApiLogAnnotion("下载文件")
    @Operation(summary = "下载文件")
    @GetMapping("/download/{fileId}")
    public ResponseEntity<?> downloadFile(@PathVariable String fileId) throws IOException {
        SDiskfileVo diskfile = diskfileService.selectByFileid(fileId);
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
