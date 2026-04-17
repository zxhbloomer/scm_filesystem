package com.xinyirun.fs.api.controller.fs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xinyirun.fs.bean.ao.result.ApiJsonResultAo;
import com.xinyirun.fs.bean.ao.result.DeleteResultAo;
import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.ao.result.UpdateResultAo;
import com.xinyirun.fs.bean.result.utils.v1.ApiResultUtil;
import com.xinyirun.fs.bean.vo.fs.STokenVo;
import com.xinyirun.fs.common.annotations.SysApiLogAnnotion;
import com.xinyirun.fs.core.service.fs.ISTokenManageService;
import com.xinyirun.fs.framework.base.controller.v1.SystemBaseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/fs/token")
@Slf4j
@Tag(name = "令牌管理")
public class FsTokenController extends SystemBaseController {

    @Autowired
    private ISTokenManageService tokenManageService;

    @SysApiLogAnnotion("分页查询令牌列表")
    @Operation(summary = "分页查询令牌列表")
    @GetMapping("/list")
    public ResponseEntity<ApiJsonResultAo<IPage<STokenVo>>> list(STokenVo searchCondition) {
        searchCondition.setOwner_user_id(getUserSession().getUser_info().getId().toString());
        return ResponseEntity.ok().body(ApiResultUtil.OK(tokenManageService.selectPage(searchCondition)));
    }

    @Operation(summary = "查询令牌详情（含关联存储）")
    @GetMapping("/{id}")
    public ResponseEntity<ApiJsonResultAo<STokenVo>> detail(@PathVariable String id) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(tokenManageService.selectById_(id)));
    }

    @SysApiLogAnnotion("新建令牌")
    @Operation(summary = "新建令牌")
    @PostMapping
    public ResponseEntity<ApiJsonResultAo<STokenVo>> insert(@RequestBody STokenVo vo) {
        vo.setOwner_user_id(getUserSession().getUser_info().getId().toString());
        InsertResultAo<STokenVo> result = tokenManageService.insert(vo);
        return ResponseEntity.ok().body(ApiResultUtil.OK(result.getData()));
    }

    @SysApiLogAnnotion("编辑令牌")
    @Operation(summary = "编辑令牌")
    @PutMapping
    public ResponseEntity<ApiJsonResultAo<Integer>> update(@RequestBody STokenVo vo) {
        UpdateResultAo<Integer> result = tokenManageService.update(vo);
        return ResponseEntity.ok().body(ApiResultUtil.OK(result.getData()));
    }

    @SysApiLogAnnotion("删除令牌")
    @Operation(summary = "删除令牌")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiJsonResultAo<Integer>> delete(@PathVariable String id) {
        DeleteResultAo<Integer> result = tokenManageService.deleteById_(id);
        return ResponseEntity.ok().body(ApiResultUtil.OK(result.getData()));
    }

    @SysApiLogAnnotion("重置密钥")
    @Operation(summary = "重置密钥")
    @PostMapping("/{id}/reset")
    public ResponseEntity<ApiJsonResultAo<String>> resetSecretKey(@PathVariable String id) {
        UpdateResultAo<String> result = tokenManageService.resetSecretKey(id);
        return ResponseEntity.ok().body(ApiResultUtil.OK(result.getData()));
    }

    @SysApiLogAnnotion("启用/禁用令牌")
    @Operation(summary = "启用/禁用令牌")
    @PostMapping("/{id}/toggle")
    public ResponseEntity<ApiJsonResultAo<Integer>> toggle(
            @PathVariable String id,
            @RequestParam Integer status) {
        UpdateResultAo<Integer> result = tokenManageService.toggleStatus(id, status);
        return ResponseEntity.ok().body(ApiResultUtil.OK(result.getData()));
    }
}
