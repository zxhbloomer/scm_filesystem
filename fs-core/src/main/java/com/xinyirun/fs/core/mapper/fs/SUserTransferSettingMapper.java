package com.xinyirun.fs.core.mapper.fs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinyirun.fs.bean.entity.fs.SUserTransferSettingEntity;
import com.xinyirun.fs.bean.vo.fs.SUserTransferSettingVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

@Repository
public interface SUserTransferSettingMapper extends BaseMapper<SUserTransferSettingEntity> {

    String common_select =
        "  SELECT t.* FROM s_user_transfer_setting t WHERE true ";

    @Select(common_select
        + "  AND t.user_id = #{p1, jdbcType=VARCHAR} LIMIT 1 ")
    SUserTransferSettingVo selectByUserId(@Param("p1") String userId);
}
