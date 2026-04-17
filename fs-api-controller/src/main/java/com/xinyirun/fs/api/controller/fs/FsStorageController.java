package com.xinyirun.fs.api.controller.fs;

import com.xinyirun.fs.bean.ao.result.ApiJsonResultAo;
import com.xinyirun.fs.bean.result.utils.v1.ApiResultUtil;
import com.xinyirun.fs.bean.vo.fs.SStoragePlatformVo;
import com.xinyirun.fs.bean.vo.fs.SStorageSettingVo;
import com.xinyirun.fs.common.annotations.SysApiLogAnnotion;
import com.xinyirun.fs.core.service.fs.ISStoragePlatformService;
import com.xinyirun.fs.core.service.fs.ISStorageSettingService;
import com.xinyirun.fs.framework.base.controller.v1.SystemBaseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 存储平台管理 Controller
 */
@RestController
@RequestMapping("/api/v1/fs/storage")
@Slf4j
@Tag(name = "存储平台管理")
public class FsStorageController extends SystemBaseController {

    @Autowired
    private ISStoragePlatformService storagePlatformService;

    @Autowired
    private ISStorageSettingService storageSettingService;

    @SysApiLogAnnotion("获取存储平台列表")
    @Operation(summary = "获取存储平台列表")
    @GetMapping("/platforms")
    public ResponseEntity<ApiJsonResultAo<List<SStoragePlatformVo>>> getPlatforms() {
        return ResponseEntity.ok().body(ApiResultUtil.OK(storagePlatformService.selectAll()));
    }

    @SysApiLogAnnotion("获取用户存储平台配置列表")
    @Operation(summary = "获取用户存储平台配置列表")
    @GetMapping("/platform/settings")
    public ResponseEntity<ApiJsonResultAo<List<SStorageSettingVo>>> getStorageSettingsByUser() {
        String userId = getUserSession().getUser_info().getId().toString();
        return ResponseEntity.ok().body(ApiResultUtil.OK(storageSettingService.selectByUserId(userId)));
    }

    @SysApiLogAnnotion("根据标识符获取存储平台详情")
    @Operation(summary = "根据标识符获取存储平台详情")
    @GetMapping("/platform/{identifier}")
    public ResponseEntity<ApiJsonResultAo<SStoragePlatformVo>> getPlatformByIdentifier(
            @PathVariable String identifier) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(storagePlatformService.selectByIdentifier(identifier)));
    }

    @SysApiLogAnnotion("新增存储平台配置")
    @Operation(summary = "新增存储平台配置")
    @PostMapping("/settings")
    public ResponseEntity<ApiJsonResultAo<Integer>> addStorageSetting(
            @RequestBody SStorageSettingVo vo) {
        String userId = getUserSession().getUser_info().getId().toString();
        vo.setUser_id(userId);
        return ResponseEntity.ok().body(ApiResultUtil.OK(storageSettingService.insert(vo).getData()));
    }

    @SysApiLogAnnotion("更新存储平台配置")
    @Operation(summary = "更新存储平台配置")
    @PutMapping("/settings")
    public ResponseEntity<ApiJsonResultAo<Integer>> updateStorageSetting(
            @RequestBody SStorageSettingVo vo) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(storageSettingService.update(vo).getData()));
    }

    @SysApiLogAnnotion("启用或禁用存储平台配置")
    @Operation(summary = "启用或禁用存储平台配置")
    @PostMapping("/settings/{id}/{action}")
    public ResponseEntity<ApiJsonResultAo<Integer>> toggleStorageSetting(
            @PathVariable String id, @PathVariable Integer action) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(
                storageSettingService.toggleEnabled(id, action == 1).getData()));
    }

    @SysApiLogAnnotion("删除存储平台配置")
    @Operation(summary = "删除存储平台配置")
    @DeleteMapping("/settings/{id}")
    public ResponseEntity<ApiJsonResultAo<Integer>> deleteStorageSetting(
            @PathVariable String id) {
        return ResponseEntity.ok().body(ApiResultUtil.OK(storageSettingService.deleteById_(id).getData()));
    }

    @SysApiLogAnnotion("获取用户已启用存储平台列表")
    @Operation(summary = "获取用户已启用存储平台列表")
    @GetMapping("/active-platforms")
    public ResponseEntity<ApiJsonResultAo<List<SStorageSettingVo>>> getActiveStoragePlatforms() {
        String userId = getUserSession().getUser_info().getId().toString();
        return ResponseEntity.ok().body(ApiResultUtil.OK(storageSettingService.selectEnabledByUserId(userId)));
    }
}
