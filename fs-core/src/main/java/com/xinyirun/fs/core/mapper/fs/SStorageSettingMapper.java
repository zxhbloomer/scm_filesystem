package com.xinyirun.fs.core.mapper.fs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinyirun.fs.bean.entity.fs.SStorageSettingEntity;
import com.xinyirun.fs.bean.vo.fs.SStorageSettingVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SStorageSettingMapper extends BaseMapper<SStorageSettingEntity> {

    String common_select =
        "  SELECT t.*, p.name as platform_name, p.icon as platform_icon, "
        + "         p.config_scheme as platform_config_scheme, p.link as platform_link, p.desc as platform_desc "
        + "  FROM s_storage_setting t "
        + "  LEFT JOIN s_storage_platform p ON t.platform_identifier = p.identifier "
        + "  WHERE t.deleted = 0 ";

    @Select(common_select
        + "  AND t.user_id = #{p1.user_id, jdbcType=VARCHAR} "
        + "  AND (t.platform_identifier = #{p1.platform_identifier, jdbcType=VARCHAR} "
        + "       OR #{p1.platform_identifier, jdbcType=VARCHAR} IS NULL) ")
    IPage<SStorageSettingVo> selectPage(Page page, @Param("p1") SStorageSettingVo searchCondition);

    @Select(common_select
        + "  AND t.user_id = #{p1, jdbcType=VARCHAR} ")
    List<SStorageSettingVo> selectByUserId(@Param("p1") String userId);

    @Select(common_select
        + "  AND t.id = #{p1, jdbcType=VARCHAR} ")
    SStorageSettingVo selectById_(@Param("p1") String id);

    @Select(common_select
        + "  AND t.user_id = #{p1, jdbcType=VARCHAR} AND t.enabled = 1 ")
    List<SStorageSettingVo> selectEnabledByUserId(@Param("p1") String userId);
}
