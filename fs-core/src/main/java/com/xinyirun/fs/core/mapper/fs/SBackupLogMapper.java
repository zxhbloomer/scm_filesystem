package com.xinyirun.fs.core.mapper.fs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinyirun.fs.bean.entity.fs.SBackupLogEntity;
import com.xinyirun.fs.bean.entity.fs.SDiskfileEntity;
import com.xinyirun.fs.bean.vo.sys.config.config.SConfigVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author htt
 * @since 2021-11-05
 */
@Repository
public interface SBackupLogMapper extends BaseMapper<SBackupLogEntity> {
    /**
     * 页面查询列表
     * @param page
     * @param searchCondition
     * @return
     */
    @Select("    "
       + "		SELECT                                                                                                              "
       + "			*                                                                                                               "
       + "		FROM                                                                                                                "
       + "			s_backup_log t1                                                                                                 "
       + "		WHERE                                                                                                               "
       + "         t1.delete_time IS NULL                                                                                           "
       + "		   AND DATE_FORMAT( t1.backup_time, '%Y-%m-%d' ) <= DATE_SUB( curdate( ), INTERVAL #{p1,jdbcType=INTEGER} DAY )     "
       + "      ")
    List<SBackupLogEntity> selectList(@Param("p1") Integer days);
}
