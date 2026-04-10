package com.xinyirun.fs.core.mapper.sys.app;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinyirun.fs.bean.entity.sys.app.SAppConfigEntity;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * app配置表 Mapper 接口
 * </p>
 *
 * @author htt
 * @since 2021-09-23
 */
@Repository
public interface SAppConfigMapper extends BaseMapper<SAppConfigEntity> {

    /**
     * @param p1
     * @return
     */
    @Select( "                                                     "
            + "    select t.*                                      "
            + "      from s_app_config t                           "
            + "     where t.app_key = #{p1}                        "
            + "                                                    ")
    SAppConfigEntity getDataByAppKey(@Param("p1") String p1);

    /**
     * @param p1
     * @param p2
     * @return
     */
    @Select( "                                                     "
            + "    select t.*                                      "
            + "      from s_app_config t                           "
            + "     where t.app_key = #{p1}                        "
            + "       and t.secret_key = #{p2}                     "
            + "                                                    ")
    SAppConfigEntity getDataByAppKeyAndSecurityKey(@Param("p1") String p1,@Param("p2") String p2);
}
