package com.xinyirun.fs.core.mapper.fs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinyirun.fs.bean.entity.fs.SFileFavoriteEntity;
import com.xinyirun.fs.bean.vo.fs.SFileFavoriteVo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SFileFavoriteMapper extends BaseMapper<SFileFavoriteEntity> {

    String common_select =
        "  SELECT f.*, d.file_name, d.file_ext, d.is_dir "
        + "  FROM s_file_favorite f "
        + "  LEFT JOIN s_diskfile d ON f.file_id = d.fileid "
        + "  WHERE true ";

    @Select(common_select
        + "  AND f.user_id = #{p1, jdbcType=VARCHAR} ORDER BY f.favorite_time DESC ")
    List<SFileFavoriteVo> selectByUserId(@Param("p1") String userId);

    @Select(common_select
        + "  AND f.user_id = #{p1, jdbcType=VARCHAR} AND f.file_id = #{p2, jdbcType=VARCHAR} ")
    SFileFavoriteVo selectByUserAndFile(@Param("p1") String userId, @Param("p2") String fileId);

    /** 联合主键删除，避免 deleteById 只用 user_id 导致删除整个用户收藏 */
    @Delete("DELETE FROM s_file_favorite WHERE user_id = #{p1} AND file_id = #{p2}")
    int deleteByUserAndFile(@Param("p1") String userId, @Param("p2") String fileId);
}
