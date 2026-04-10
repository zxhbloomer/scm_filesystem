package com.xinyirun.fs.core.serviceimpl.fs;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinyirun.fs.bean.entity.fs.SBackupLogEntity;
import com.xinyirun.fs.bean.entity.fs.SDiskfileEntity;
import com.xinyirun.fs.bean.entity.log.operate.SLogOperEntity;
import com.xinyirun.fs.bean.entity.sys.app.SAppConfigEntity;
import com.xinyirun.fs.bean.entity.sys.config.config.SConfigEntity;
import com.xinyirun.fs.bean.vo.fs.SDiskfileVo;
import com.xinyirun.fs.common.annotations.SysLogAnnotion;
import com.xinyirun.fs.common.constant.SystemConstant;
import com.xinyirun.fs.common.utils.LocalDateTimeUtils;
import com.xinyirun.fs.common.utils.bean.BeanUtilsSupport;
import com.xinyirun.fs.core.mapper.fs.SBackupLogMapper;
import com.xinyirun.fs.core.mapper.fs.SDiskfileMapper;
import com.xinyirun.fs.core.mapper.sys.app.SAppConfigMapper;
import com.xinyirun.fs.core.service.fs.ISDiskfileService;
import com.xinyirun.fs.core.service.sys.app.ISAppConfigService;
import com.xinyirun.fs.core.service.sys.app.token.ISTokenService;
import com.xinyirun.fs.core.service.sys.config.config.ISConfigService;
import com.xinyirun.fs.core.serviceimpl.sys.app.SAppConfigServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author htt
 * @since 2021-11-05
 */
@Service
@Slf4j
public class SDiskfileServiceImpl extends ServiceImpl<SDiskfileMapper, SDiskfileEntity> implements ISDiskfileService {

    @Autowired
    ISTokenService iSTokenService;

    @Autowired
    private ISConfigService isConfigService;

    @Autowired
    private SBackupLogMapper sBackupLogMapper;

    /**
     * 保存文件
     * @param map
     * @param uuid
     * @param file
     * @param fileName
     * @param fileUrl
     * @param sAppConfigEntity
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SDiskfileVo dbSave(Map<String, Object> map, String uuid, MultipartFile file, String fileName, String fileUrl, SAppConfigEntity sAppConfigEntity) {
        // 数据库存储
        SDiskfileEntity dbFile = new SDiskfileEntity();
        String fileId = uuid;
        dbFile.setFileid(fileId);
        dbFile.setAppid(sAppConfigEntity.getId());
        dbFile.setFile_ext(file.getContentType());
        dbFile.setFile_flag("1");
        dbFile.setFile_name(fileName);
        dbFile.setFile_size(BigDecimal.valueOf(file.getSize()));
        dbFile.setIspublic("1");
        dbFile.setUpload_date(LocalDateTime.now());
        dbFile.setUpload_user(sAppConfigEntity.getName());
        dbFile.setUrldisk(map.get("local").toString());
        dbFile.setFile_url(fileUrl);

        super.save(dbFile);

        SDiskfileVo rtn = (SDiskfileVo) BeanUtilsSupport.copyProperties(dbFile, SDiskfileVo.class);
        return rtn;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SDiskfileVo dbSaveOss(Map<String, Object> map, String uuid, MultipartFile file, String fileName, String fileUrl, SAppConfigEntity sAppConfigEntity) {
        // 数据库存储
        SDiskfileEntity dbFile = new SDiskfileEntity();
        dbFile.setFileid(uuid);
        dbFile.setAppid(sAppConfigEntity.getId());
        dbFile.setFile_ext(file.getContentType());
        dbFile.setFile_flag("1");
        dbFile.setFile_name(fileName);
        dbFile.setFile_size(BigDecimal.valueOf(file.getSize()));
        dbFile.setIspublic("1");
        dbFile.setUpload_date(LocalDateTime.now());
        dbFile.setUpload_user(sAppConfigEntity.getName());
        dbFile.setUrlalioss(map.get("alioss").toString());
        dbFile.setFile_url(fileUrl);

        super.save(dbFile);

        return (SDiskfileVo) BeanUtilsSupport.copyProperties(dbFile, SDiskfileVo.class);
    }

    @Override
    @SysLogAnnotion("定时任务：删除临时目录启动")
    public void deleteDownloadFile() {
        SConfigEntity tempDir = isConfigService.getDataByKey(SystemConstant.TEMP_DIR);
        SConfigEntity tempDeleteMinutes = isConfigService.getDataByKey(SystemConstant.TEMP_DELETE_MINUTES);

        deleteFileDate(tempDir.getValue(), Integer.parseInt(tempDeleteMinutes.getValue()));
    }

    @Override
    @SysLogAnnotion("定时任务：删除待删除文件启动")
    @Transactional(rollbackFor = Exception.class)
    public void deleteBackupFile() {

        // 获取配置  是否自动删除待删除文件 0-否 1-是
        SConfigEntity sConfigEntity = isConfigService.getDataByKey(SystemConstant.AUTO_DELETE);
        if ("0".equals(sConfigEntity.getValue())) {
            return;
        }

        SConfigEntity delete_hours = isConfigService.getDataByKey(SystemConstant.DELETE_DAYS);

        List<SBackupLogEntity> list = sBackupLogMapper.selectList(Integer.parseInt(delete_hours.getValue()));

        for (SBackupLogEntity entity: list) {
            File file = new File(entity.getDel_urldisk());
            if (file.delete()) {     //再删除自己本身的文件夹
                log.info(LocalDateTime.now() + "删除成功:" + file.getName());
            } else {
                log.info(LocalDateTime.now() + "删除失败:" + file.getName());
            }
            entity.setDelete_time(LocalDateTime.now());
            sBackupLogMapper.updateById(entity);
        }

    }

    /**
     * 删除指定目录下前生成的文件
     */
    private void deleteFileDate(String dir, Integer minutes) {
        //时间，若是删除多个小时之前的文件，修改此处即可
        Date date = new Date(System.currentTimeMillis() - LocalDateTimeUtils.MINUTE_IN_MILLIS*minutes);
        File file_dir = new File(dir);
        File[] files = file_dir.listFiles();
        if (files != null) {  //这里尽量判断非空文件
            for (File file : files) {
                if (new Date(file.lastModified()).before(date)) {
                    deleteDirectoryLegacyIO(file);
                }
            }
        }
    }

    /**
     * 删除目录下的内容
     */
    @SysLogAnnotion("定时任务：删除临时目录文件")
    private void deleteDirectoryLegacyIO(File file) {
        File[] list = file.listFiles();  //无法做到list多层文件夹数据
        if (list != null) {
            for (File temp : list) {     //先去递归删除子文件夹及子文件
                deleteDirectoryLegacyIO(temp);   //注意这里是递归调用
            }
        }

        if (file.delete()) {     //再删除自己本身的文件夹
            log.info(LocalDateTime.now() + "删除成功:" + file.getName());
        } else {
            log.info(LocalDateTime.now() + "删除失败:" + file.getName());
        }
    }



}
