package com.xinyirun.fs.core.mapper.fs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinyirun.fs.bean.entity.fs.SStoragePlatformEntity;
import com.xinyirun.fs.bean.vo.fs.SStoragePlatformVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SStoragePlatformMapper extends BaseMapper<SStoragePlatformEntity> {

    String common_select =
        "  SELECT t.* FROM s_storage_platform t WHERE true ";

    @Select(common_select)
    List<SStoragePlatformVo> selectAll();

    @Select(common_select
        + "  AND t.identifier = #{p1, jdbcType=VARCHAR} ")
    SStoragePlatformVo selectByIdentifier(@Param("p1") String identifier);
}
