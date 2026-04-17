package com.xinyirun.fs.api.controller.fs;

import com.xinyirun.fs.bean.ao.result.ApiJsonResultAo;
import com.xinyirun.fs.bean.bo.session.user.UserSessionBo;
import com.xinyirun.fs.bean.entity.master.user.MUserEntity;
import com.xinyirun.fs.bean.result.utils.v1.ApiResultUtil;
import com.xinyirun.fs.bean.vo.fs.SUserTransferSettingVo;
import com.xinyirun.fs.common.annotations.SysApiLogAnnotion;
import com.xinyirun.fs.core.mapper.master.user.MUserMapper;
import com.xinyirun.fs.core.service.fs.ISUserTransferSettingService;
import com.xinyirun.fs.framework.base.controller.v1.SystemBaseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户信息 Controller（供前端获取当前登录用户信息）
 */
@RestController
@RequestMapping("/api/v1/fs/user")
@Slf4j
@Tag(name = "用户信息")
public class FsUserController extends SystemBaseController {

    @Autowired
    private MUserMapper mUserMapper;

    @Autowired
    private ISUserTransferSettingService transferSettingService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @SysApiLogAnnotion("获取当前登录用户信息")
    @Operation(summary = "获取当前登录用户信息")
    @GetMapping("/info")
    public ResponseEntity<ApiJsonResultAo<UserInfoVo>> getUserInfo() {
        UserSessionBo session = getUserSession();
        if (session == null || session.getUser_info() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        MUserEntity user = session.getUser_info();
        return ResponseEntity.ok().body(ApiResultUtil.OK(toVo(user)));
    }

    @SysApiLogAnnotion("更新用户信息")
    @Operation(summary = "更新用户信息")
    @PutMapping("/info")
    public ResponseEntity<ApiJsonResultAo<UserInfoVo>> updateUserInfo(@RequestBody Map<String, String> body) {
        UserSessionBo session = getUserSession();
        if (session == null || session.getUser_info() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        MUserEntity user = session.getUser_info();
        if (body.containsKey("nickname")) {
            // login_name 不允许修改，nickname 映射到 introduction
            user.setIntroduction(body.get("nickname"));
        }
        if (body.containsKey("avatar")) {
            user.setAvatar(body.get("avatar"));
        }
        mUserMapper.updateById(user);
        // 刷新 session
        session.setUser_info(mUserMapper.selectById(user.getId()));
        return ResponseEntity.ok().body(ApiResultUtil.OK(toVo(session.getUser_info())));
    }

    @SysApiLogAnnotion("修改密码")
    @Operation(summary = "修改密码")
    @PutMapping("/password")
    public ResponseEntity<ApiJsonResultAo<String>> changePassword(@RequestBody Map<String, String> body) {
        UserSessionBo session = getUserSession();
        if (session == null || session.getUser_info() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");
        MUserEntity user = session.getUser_info();
        if (!passwordEncoder.matches(oldPassword, user.getPwd())) {
            return ResponseEntity.badRequest().body(null);
        }
        user.setPwd(passwordEncoder.encode(newPassword));
        mUserMapper.updateById(user);
        return ResponseEntity.ok().body(ApiResultUtil.OK("密码修改成功"));
    }

    @Operation(summary = "获取传输设置")
    @GetMapping("/transfer/setting")
    public ResponseEntity<ApiJsonResultAo<TransferSettingVo>> getTransferSetting() {
        String userId = getUserSession().getUser_info().getId().toString();
        SUserTransferSettingVo vo = transferSettingService.selectByUserId(userId);
        if (vo == null) {
            // 返回默认值
            TransferSettingVo defaults = new TransferSettingVo();
            defaults.setUserId(userId);
            defaults.setConcurrentUploadQuantity(3);
            defaults.setConcurrentDownloadQuantity(3);
            defaults.setChunkSize(5 * 1024 * 1024L);
            defaults.setDownloadSpeedLimit(0);
            defaults.setIsDefaultDownloadLocation(0);
            return ResponseEntity.ok().body(ApiResultUtil.OK(defaults));
        }
        return ResponseEntity.ok().body(ApiResultUtil.OK(toTransferSettingVo(vo)));
    }

    @SysApiLogAnnotion("更新传输设置")
    @Operation(summary = "更新传输设置")
    @PutMapping("/transfer/setting")
    public ResponseEntity<ApiJsonResultAo<TransferSettingVo>> updateTransferSetting(
            @RequestBody TransferSettingVo cmd) {
        String userId = getUserSession().getUser_info().getId().toString();
        SUserTransferSettingVo existing = transferSettingService.selectByUserId(userId);
        SUserTransferSettingVo vo = new SUserTransferSettingVo();
        vo.setUser_id(userId);
        vo.setDownload_location(cmd.getDownloadLocation());
        vo.setIs_default_download_location(cmd.getIsDefaultDownloadLocation() != null && cmd.getIsDefaultDownloadLocation() == 1);
        vo.setDownload_speed_limit(cmd.getDownloadSpeedLimit());
        vo.setConcurrent_upload_quantity(cmd.getConcurrentUploadQuantity());
        vo.setConcurrent_download_quantity(cmd.getConcurrentDownloadQuantity());
        vo.setChunk_size(cmd.getChunkSize());
        if (existing == null) {
            transferSettingService.insert(vo);
        } else {
            vo.setId(existing.getId());
            transferSettingService.update(vo);
        }
        return ResponseEntity.ok().body(ApiResultUtil.OK(toTransferSettingVo(vo)));
    }

    // ==================== 内部 VO ====================

    private UserInfoVo toVo(MUserEntity user) {
        UserInfoVo vo = new UserInfoVo();
        vo.setId(user.getId().toString());
        vo.setUsername(user.getLogin_name());
        vo.setNickname(user.getIntroduction() != null ? user.getIntroduction() : user.getLogin_name());
        vo.setAvatar(user.getAvatar());
        vo.setStatus(Boolean.TRUE.equals(user.getIs_enable()) ? 0 : 1);
        return vo;
    }

    private TransferSettingVo toTransferSettingVo(SUserTransferSettingVo vo) {
        TransferSettingVo result = new TransferSettingVo();
        result.setId(vo.getId());
        result.setUserId(vo.getUser_id());
        result.setDownloadLocation(vo.getDownload_location());
        result.setIsDefaultDownloadLocation(Boolean.TRUE.equals(vo.getIs_default_download_location()) ? 1 : 0);
        result.setDownloadSpeedLimit(vo.getDownload_speed_limit() != null ? vo.getDownload_speed_limit() : 0);
        result.setConcurrentUploadQuantity(vo.getConcurrent_upload_quantity() != null ? vo.getConcurrent_upload_quantity() : 3);
        result.setConcurrentDownloadQuantity(vo.getConcurrent_download_quantity() != null ? vo.getConcurrent_download_quantity() : 3);
        result.setChunkSize(vo.getChunk_size() != null ? vo.getChunk_size() : 5 * 1024 * 1024L);
        return result;
    }

    @Getter
    @Data
    public static class UserInfoVo {
        private String id;
        private String username;
        private String nickname;
        private String email;
        private String avatar;
        private Integer status;
    }

    @Data
    public static class TransferSettingVo {
        private Long id;
        private String userId;
        private String downloadLocation;
        private Integer isDefaultDownloadLocation;
        private Integer downloadSpeedLimit;
        private Integer concurrentUploadQuantity;
        private Integer concurrentDownloadQuantity;
        private Long chunkSize;
    }
}
