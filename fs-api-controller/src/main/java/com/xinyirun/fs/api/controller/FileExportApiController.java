package com.xinyirun.fs.api.controller;

import com.xinyirun.fs.bean.entity.sys.app.SAppConfigEntity;
import com.xinyirun.fs.bean.entity.sys.config.config.SConfigEntity;
import com.xinyirun.fs.bean.vo.fs.BExportFileItemVo;
import com.xinyirun.fs.bean.vo.fs.BExportVo;
import com.xinyirun.fs.common.annotations.SysApiLogAnnotion;
import com.xinyirun.fs.common.constant.SystemConstant;
import com.xinyirun.fs.common.utils.DateTimeUtil;
import com.xinyirun.fs.common.utils.LocalDateTimeUtils;
import com.xinyirun.fs.common.utils.UuidUtil;
import com.xinyirun.fs.common.utils.string.StringUtil;
import com.xinyirun.fs.common.utils.zip.ZipUtil;
import com.xinyirun.fs.core.service.sys.app.token.ISTokenService;
import com.xinyirun.fs.core.service.sys.config.config.ISConfigService;
import com.xinyirun.fs.filemanager.config.alioss.template.AliyunOssTemplate;
import com.xinyirun.fs.filemanager.impl.AliOssStorageService;
import com.xinyirun.fs.framework.base.controller.v1.SystemBaseController;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import jodd.io.NetUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author zhangxh
 */
@RestController
@RequestMapping(value = "/api/service/v1")
@Slf4j
@Tag(name = "文件导出")
public class FileExportApiController  extends SystemBaseController {

    @Autowired
    private ISConfigService isConfigService;

    @Autowired
    ISTokenService iSTokenService;

    @Autowired
    private AliyunOssTemplate aliyunOssTemplate;

    @SysApiLogAnnotion("文件导出接口")
    @Operation(summary = "文件导出接口")
    @PostMapping("/export")
    public String export(@RequestBody(required = false) BExportVo vo, HttpServletRequest req) throws Exception {
        // 文件临时保存目录
        // 获取配置
        SConfigEntity sConfigEntity = isConfigService.getDataByKey(SystemConstant.TEMP_DIR);
        SConfigEntity sConfigEntity1 = isConfigService.getDataByKey(SystemConstant.TEMP_URI);
        // 导出方式
        SConfigEntity exportType = isConfigService.getDataByKey(SystemConstant.EXPORT_TYPE);

        // 获取配置
        SAppConfigEntity sAppConfigEntity = iSTokenService.getDataByAppKey(req.getParameter("app_key"));

        String uuid = UuidUtil.randomUUID();
        String fileName = LocalDateTimeUtils.formatNow(DateTimeUtil.YYYYMMDD) + ".zip";
        String outDir = sConfigEntity.getValue() + '/' + uuid + '/' + fileName;
        log.debug("----------------------导出开始------------------------------"+LocalDateTime.now());
        String path = getSrcDir(vo.getItems(), uuid);

        ZipUtil.toZip(new String[]{path}, outDir, Boolean.TRUE);

        if ("0".equals(exportType.getValue())) {
            // 本地
            String url = sAppConfigEntity.getBase_uri() + sConfigEntity1.getValue() + File.separator + uuid + File.separator + fileName;

            log.debug("local导出文件url:"+url);
            log.debug("----------------------local导出结束------------------------------"+LocalDateTime.now());
            return url;
        } else if ("1".equals(exportType.getValue())) {
            // oss
            String str = outDir.substring(1);

            log.debug("上传到oss开始");
            aliyunOssTemplate.upload(str, new File(outDir));
            log.debug("上传到oss结束");

            String url = sAppConfigEntity.getAlioss_uri() + str;

            log.debug("oss导出文件url:"+url);
            log.debug("----------------------oss导出结束------------------------------"+LocalDateTime.now());
            return  url;
        }

        return null;
    }

    private String getSrcDir(List<BExportFileItemVo> list, String uuid) throws Exception {
        // 文件临时保存目录
        // 获取配置
        SConfigEntity tempDir = isConfigService.getDataByKey(SystemConstant.TEMP_DIR);
        // 文件保存目录
        SConfigEntity dataDir = isConfigService.getDataByKey(SystemConstant.DATA_DIR);


        String data_dir = dataDir.getValue();

        String path = tempDir.getValue() + '/' + uuid;
        for (BExportFileItemVo vo : list) {

            if (StringUtil.isEmpty(vo.getFileName())) {
                File file = new File(path + vo.getDirName());
                if (!file.exists()) {
                    file.mkdirs();
                }
            } else {
                // 获取文件
                byte[] bytes = NetUtil.downloadBytes(vo.getUrl().toString());
//                byte[] bytes = file2byte(new File(vo.getUrl().replace("/file",data_dir)));
                String pathStr = path + '/'+vo.getDirName()+'/'+vo.getFileName();
                log.debug("下载文件到临时目录："+pathStr);
                FileUtils.writeByteArrayToFile(new File(pathStr), bytes);
            }

        }
        return path + '/' + LocalDateTimeUtils.formatNow(DateTimeUtil.YYYYMMDD);
    }

    /**
     * 将文件转换成byte数组
     * @param file
     * @return
     */
    private byte[] file2byte(File file){
        byte[] buffer = null;
        try
        {
            FileInputStream fis = new FileInputStream(file);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] b = new byte[1024];
            int n;
            while ((n = fis.read(b)) != -1)
            {
                bos.write(b, 0, n);
            }
            fis.close();
            bos.close();
            buffer = bos.toByteArray();
        }catch (FileNotFoundException e){
            e.printStackTrace();
        }catch (IOException e){
            e.printStackTrace();
        }
        return buffer;
    }

}
