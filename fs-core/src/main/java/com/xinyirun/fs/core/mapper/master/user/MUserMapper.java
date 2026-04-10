package com.xinyirun.fs.core.mapper.master.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinyirun.fs.bean.entity.master.user.MUserEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 *  用户表 Mapper 接口
 * </p>
 *
 * @author jobob
 * @since 2019-06-24
 */
@Repository
public interface MUserMapper extends BaseMapper<MUserEntity> {

    /**
     * login by name
     * @param p1
     * @return
     */
    @Select( "                                                 "
        + "    select t.*                                      "
        + "      from m_user t                                 "
        + "     where t.login_name = #{p1}                       "
        + "                                                    ")
    MUserEntity getDataByName(@Param("p1") String p1);


}
