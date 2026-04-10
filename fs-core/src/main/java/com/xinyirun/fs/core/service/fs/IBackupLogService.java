package com.xinyirun.fs.core.service.fs;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xinyirun.fs.bean.entity.fs.SBackupLogEntity;
import com.xinyirun.fs.bean.entity.fs.SDiskfileEntity;
import com.xinyirun.fs.bean.entity.sys.app.SAppConfigEntity;
import com.xinyirun.fs.bean.vo.fs.SBackupLogVo;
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
public interface IBackupLogService extends IService<SBackupLogEntity> {

    public void insert(SBackupLogVo vo) ;

}
