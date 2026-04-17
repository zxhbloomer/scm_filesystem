package com.xinyirun.fs.api.controller.fs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xinyirun.fs.bean.ao.result.ApiJsonResultAo;
import com.xinyirun.fs.bean.result.utils.v1.ApiResultUtil;
import com.xinyirun.fs.bean.vo.common.condition.PageCondition;
import com.xinyirun.fs.bean.vo.fs.SDiskfileVo;
import com.xinyirun.fs.common.annotations.SysApiLogAnnotion;
import com.xinyirun.fs.core.service.fs.ISDiskfileService;
import com.xinyirun.fs.framework.base.controller.v1.SystemBaseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 回收站 Controller
 */
@RestController
@RequestMapping("/api/v1/fs/file/recycle")
@Slf4j
@Tag(name = "回收站管理")
public class FsRecycleController extends SystemBaseController {

    @Autowired
    private ISDiskfileService diskfileService;

    @SysApiLogAnnotion("获取回收站列表")
    @Operation(summary = "获取回收站列表（分页）")
    @GetMapping("/pages")
    public ResponseEntity<ApiJsonResultAo<IPage<SDiskfileVo>>> getRecyclePages(
            @RequestParam(required = false, defaultValue = "1") Integer current,
            @RequestParam(required = false, defaultValue = "50") Integer size) {
        String userId = getUserSession().getUser_info().getId().toString();
        SDiskfileVo searchCondition = new SDiskfileVo();
        searchCondition.setUser_id(userId);
        PageCondition page = new PageCondition();
        page.setCurrent(current);
        page.setSize(size);
        searchCondition.setPageCondition(page);
        return ResponseEntity.ok().body(ApiResultUtil.OK(diskfileService.selectRecyclePage(searchCondition)));
    }

    @SysApiLogAnnotion("恢复文件")
    @Operation(summary = "从回收站恢复文件")
    @PutMapping("/recycles")
    public ResponseEntity<ApiJsonResultAo<Integer>> restoreFiles(@RequestBody List<String> fileIds) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(diskfileService.restoreFromRecycle(fileIds).getData()));
    }

    @SysApiLogAnnotion("永久删除文件")
    @Operation(summary = "永久删除文件（不可恢复）")
    @DeleteMapping("/recycles")
    public ResponseEntity<ApiJsonResultAo<Integer>> permanentlyDeleteFiles(@RequestBody List<String> fileIds) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(diskfileService.permanentlyDelete(fileIds).getData()));
    }

    @SysApiLogAnnotion("清空回收站")
    @Operation(summary = "清空回收站")
    @DeleteMapping("/recycles/clear")
    public ResponseEntity<ApiJsonResultAo<Integer>> clearRecycles() {
        String userId = getUserSession().getUser_info().getId().toString();
        return ResponseEntity.ok().body(ApiResultUtil.OK(diskfileService.clearRecycle(userId).getData()));
    }
}
