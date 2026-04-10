package com.xinyirun.fs.api.controller;

import com.xinyirun.fs.bean.ao.result.ApiJsonResultAo;
import com.xinyirun.fs.bean.entity.sys.app.SAppConfigEntity;
import com.xinyirun.fs.bean.result.utils.v1.ApiResultUtil;
import com.xinyirun.fs.bean.vo.fs.BackupFileVo;
import com.xinyirun.fs.bean.vo.fs.SBackupLogVo;
import com.xinyirun.fs.bean.vo.fs.SDiskfileVo;
import com.xinyirun.fs.common.annotations.SysApiLogAnnotion;
import com.xinyirun.fs.common.properies.FsConfigUrlProperties;
import com.xinyirun.fs.common.utils.UuidUtil;
import com.xinyirun.fs.core.service.fs.IBackupLogService;
import com.xinyirun.fs.core.service.fs.ISDiskfileService;
import com.xinyirun.fs.core.service.sys.app.token.ISTokenService;
import com.xinyirun.fs.core.service.sys.config.config.ISConfigService;
import com.xinyirun.fs.filemanager.impl.CommonStorageService;
import com.xinyirun.fs.framework.base.controller.v1.SystemBaseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * @author zhangxh
 */
@RestController
@RequestMapping(value = "/api/service/v1")
@Slf4j
@Tag(name = "文件备份")
public class FileBackupApiController extends SystemBaseController {

    @Autowired
    private ISConfigService isConfigService;

    @Autowired
    private ISTokenService iSTokenService;

    @Autowired
    private CommonStorageService storageService;

    @Autowired
    private ISDiskfileService isDiskfileService;

    @Autowired
    private IBackupLogService iBackupLogService;

    @Autowired
    private FsConfigUrlProperties urlProperties;

    @SysApiLogAnnotion("文件备份接口")
    @Operation(summary = "文件备份接口")
    @PostMapping("/backup")
    public BackupFileVo backup(@RequestBody(required = false) BackupFileVo vo) throws Exception {

        log.debug("=======================文件备份到oss开始=======================");

        // 获取配置
        SAppConfigEntity sAppConfigEntity = iSTokenService.getDataByAppKey(vo.getApp_key());

        // 获取配置
//        SConfigEntity sConfigEntity = isConfigService.getDataByKey(SystemConstant.DELETE_DIR);

        // 文件保存目录
//        SConfigEntity dataDir = isConfigService.getDataByKey(SystemConstant.DATA_DIR);

        String data_dir = urlProperties.getDataDir();

        for (SBackupLogVo item:vo.getItems()) {

//            if (isFileUploading()) {
//                log.info("=======================sleep=====================================");
//                Thread.sleep(3000);
//            }
            try {

                // 阿里云OSS不支持首个字符为'/'，因为在此处作特殊处理，去掉路径中第一个'/'
                String str = item.getOriginal_urldisk().substring(1);
                // 取得文件在服务器中的物理地址
                item.setOriginal_urldisk(item.getOriginal_urldisk().replace("/file",data_dir));
                File file = new File(item.getOriginal_urldisk());
                final byte[] fileBytes = java.nio.file.Files.readAllBytes(file.toPath());
                final String fileName = file.getName();
                MultipartFile multipartFile = new MultipartFile() {
                    @Override public String getName() { return fileName; }
                    @Override public String getOriginalFilename() { return fileName; }
                    @Override public String getContentType() { return "application/octet-stream"; }
                    @Override public boolean isEmpty() { return fileBytes.length == 0; }
                    @Override public long getSize() { return fileBytes.length; }
                    @Override public byte[] getBytes() { return fileBytes; }
                    @Override public java.io.InputStream getInputStream() { return new java.io.ByteArrayInputStream(fileBytes); }
                    @Override public void transferTo(java.io.File dest) throws IllegalStateException, java.io.IOException { java.nio.file.Files.write(dest.toPath(), fileBytes); }
                };
                // 文件上传到alioss并取得新url
                String url_new = sAppConfigEntity.getAlioss_uri() + doUpload(str, multipartFile);
                String fileUuid = UuidUtil.randomUUID();
                Map<String,Object> rtn = new HashMap<>();
                rtn.put("alioss",url_new);
                // 往s_diskfile插入一条新数据
                SDiskfileVo dbFile = isDiskfileService.dbSaveOss(rtn, fileUuid, multipartFile, fileName, url_new, sAppConfigEntity);

                // 移动文件到待删除目录 定时任务删除
                log.debug("=======================移动文件到待删除目录开始=======================");
                moveFile(item.getOriginal_urldisk(), urlProperties.getDeleteDir()+item.getOriginal_urldisk());
                log.debug("=======================移动文件到待删除目录结束=======================");

                // 设置 s_backup_log 数据 并返回给外部系统
                item.setDel_urldisk(urlProperties.getDeleteDir()+item.getOriginal_urldisk());
                item.setSource_file_size(dbFile.getFile_size().longValue());
                item.setTarget_file_id(dbFile.getId());
                item.setTransfer_time(LocalDateTime.now());
                item.setBackup_time(LocalDateTime.now());

                item.setTarget_file_url(url_new);
                item.setTarget_file_id(dbFile.getId());
                item.setTarget_file_size(dbFile.getFile_size().longValue());
                item.setRemark("ok");
                item.setStatus(true);

                // 往s_backup_log插入数据
                iBackupLogService.insert(item);

            } catch (Exception e) {
                item.setStatus(false);
                item.setRemark(e.getMessage());
                // 往s_backup_log插入数据
                iBackupLogService.insert(item);
                log.error(e.getMessage());
                e.printStackTrace();
            }
        }

        log.debug("=======================文件备份到oss结束=======================");
        return vo;
    }

    @SysApiLogAnnotion("文件备份接口")
    @Operation(summary = "文件备份接口")
    @PostMapping("/backup/delete")
    public ResponseEntity<ApiJsonResultAo<String>> delete(@RequestBody(required = false) BackupFileVo vo) throws Exception {
        isDiskfileService.deleteBackupFile();
        return ResponseEntity.ok().body(ApiResultUtil.OK("ok"));
    }

    /**
     * 文件上传
     */
    public String doUpload(String filePath, MultipartFile file) {

        return storageService.backupStore(filePath, file);
    }

    private void moveFile(String src, String dest) {

        try {
            File srcFile = new File(src);
            //文件输入流，用于读取要复制的文件
            FileInputStream fileInputStream = new FileInputStream(srcFile);

            //要生成的新文件（指定路径如果没有则创建）
            File destfile = new File(dest);
            //获取父目录
            File fileParent = destfile .getParentFile();
            //判断是否存在
            if (!fileParent.exists()) {
                // 创建父目录文件夹
                fileParent.mkdirs();
            }
            //判断文件是否存在
            if (!destfile.exists()) {
                 //创建文件
                destfile.createNewFile();
            }
            //新文件输出流
            log.debug("----------------------复制新文件开始------------------------------"+LocalDateTime.now());
            FileOutputStream fileOutputStream = new FileOutputStream (destfile);
            byte[] buffer= new byte[1024];
            int len;
            //将文件流信息读取文件缓存区，如果读取结果不为-1就代表文件没有读取完毕，反之已经读取完毕
            while ((len=fileInputStream.read(buffer))!=-1) {
                fileOutputStream.write(buffer, 0, len);
                fileOutputStream.flush();
            }
            log.debug("----------------------复制新文件结束------------------------------"+LocalDateTime.now());
            fileInputStream.close();
            fileOutputStream.close();

            // 删除旧文件
            log.debug("----------------------删除旧文件开始------------------------------"+LocalDateTime.now());
            log.info("删除文件："+ srcFile.getAbsoluteFile());
            srcFile.delete();
            log.debug("----------------------删除旧文件结束------------------------------"+LocalDateTime.now());
        } catch (IOException e) {
            log.info("Exception while moving file: " + e.getMessage());
        }
    }

}
