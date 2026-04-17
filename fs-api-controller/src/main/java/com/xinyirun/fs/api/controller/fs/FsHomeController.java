package com.xinyirun.fs.api.controller.fs;

import com.xinyirun.fs.bean.ao.result.ApiJsonResultAo;
import com.xinyirun.fs.bean.result.utils.v1.ApiResultUtil;
import com.xinyirun.fs.bean.vo.fs.FsHomeVo;
import com.xinyirun.fs.common.annotations.SysApiLogAnnotion;
import com.xinyirun.fs.core.service.fs.ISDiskfileService;
import com.xinyirun.fs.framework.base.controller.v1.SystemBaseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页统计 Controller
 */
@RestController
@RequestMapping("/api/v1/fs/home")
@Slf4j
@Tag(name = "首页统计")
public class FsHomeController extends SystemBaseController {

    @Autowired
    private ISDiskfileService diskfileService;

    @SysApiLogAnnotion("获取首页统计信息")
    @Operation(summary = "获取首页统计信息")
    @GetMapping("/info")
    public ResponseEntity<ApiJsonResultAo<FsHomeVo>> getHomeInfo(
            @RequestParam(required = false, defaultValue = "2") Integer unit,
            @RequestParam(required = false, defaultValue = "1") Integer dateType) {
        String userId = getUserSession().getUser_info().getId().toString();
        return ResponseEntity.ok().body(ApiResultUtil.OK(diskfileService.getHomeInfo(userId, unit, dateType)));
    }
}
