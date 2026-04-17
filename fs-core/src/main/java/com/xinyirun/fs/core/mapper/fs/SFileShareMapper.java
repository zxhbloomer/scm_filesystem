package com.xinyirun.fs.core.mapper.fs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinyirun.fs.bean.entity.fs.SFileShareEntity;
import com.xinyirun.fs.bean.vo.fs.SFileShareVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SFileShareMapper extends BaseMapper<SFileShareEntity> {

    String common_select =
        "  SELECT t.* FROM s_file_share t WHERE true ";

    @Select(common_select
        + "  AND t.user_id = #{p1.user_id, jdbcType=VARCHAR} "
        + "  AND (t.share_name LIKE CONCAT('%', #{p1.share_name, jdbcType=VARCHAR}, '%') "
        + "       OR #{p1.share_name, jdbcType=VARCHAR} IS NULL) "
        + "  ORDER BY t.c_time DESC ")
    IPage<SFileShareVo> selectPage(Page page, @Param("p1") SFileShareVo searchCondition);

    @Select(common_select
        + "  AND t.id = #{p1, jdbcType=VARCHAR} ")
    SFileShareVo selectById_(@Param("p1") String id);

    @Select(common_select
        + "  AND t.user_id = #{p1, jdbcType=VARCHAR} ORDER BY t.c_time DESC ")
    List<SFileShareVo> selectByUserId(@Param("p1") String userId);

    @Select("SELECT COUNT(*) FROM s_file_share WHERE user_id = #{p1}")
    Long countByUserId(@Param("p1") String userId);
}
