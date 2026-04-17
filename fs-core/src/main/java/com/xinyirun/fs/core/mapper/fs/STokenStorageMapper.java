package com.xinyirun.fs.core.mapper.fs;

import com.xinyirun.fs.bean.entity.fs.STokenStorageEntity;
import com.xinyirun.fs.bean.vo.fs.STokenVo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface STokenStorageMapper {

    @Insert("INSERT INTO s_token_storage(token_id, setting_id, weight) VALUES(#{token_id}, #{setting_id}, #{weight})")
    int insert(STokenStorageEntity entity);

    @Delete("DELETE FROM s_token_storage WHERE token_id = #{tokenId}")
    int deleteByTokenId(@Param("tokenId") String tokenId);

    @Select("SELECT ts.token_id, ts.setting_id, ts.weight, ss.remark, ss.enabled AS setting_enabled, "
          + "sp.name AS platform_name, sp.identifier AS platform_identifier "
          + "FROM s_token_storage ts "
          + "LEFT JOIN s_storage_setting ss ON ts.setting_id = ss.id AND ss.deleted = 0 "
          + "LEFT JOIN s_storage_platform sp ON ss.platform_identifier = sp.identifier "
          + "WHERE ts.token_id = #{p1}")
    List<STokenVo.TokenStorageItem> selectByTokenId(@Param("p1") String tokenId);
}
