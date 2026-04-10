package com.xinyirun.fs.core.service.fs;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xinyirun.fs.bean.entity.fs.SDiskfileEntity;
import com.xinyirun.fs.bean.entity.sys.app.SAppConfigEntity;
import com.xinyirun.fs.bean.vo.fs.SDiskfileVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author htt
 * @since 2021-11-05
 */
public interface ISDiskfileService extends IService<SDiskfileEntity> {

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
    public SDiskfileVo dbSave(Map<String,Object> map,
                              String uuid,
                              MultipartFile file,
                              String fileName,
                              String fileUrl,
                              SAppConfigEntity sAppConfigEntity
    ) ;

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
    public SDiskfileVo dbSaveOss(Map<String,Object> map,
                              String uuid,
                              MultipartFile file,
                              String fileName,
                              String fileUrl,
                              SAppConfigEntity sAppConfigEntity
    ) ;

    public void deleteDownloadFile();

    public void deleteBackupFile();
}
