package com.xinyirun.fs.core.mapper.fs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinyirun.fs.bean.entity.fs.STokenEntity;
import com.xinyirun.fs.bean.vo.fs.STokenVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface STokenMapper extends BaseMapper<STokenEntity> {

    String common_select = "SELECT t.* FROM s_token t WHERE t.deleted = 0 ";

    @Select(common_select + "AND t.owner_user_id = #{p1} ORDER BY t.c_time DESC")
    List<STokenVo> selectByUserId(@Param("p1") String userId);

    @Select(common_select + "AND t.id = #{p1}")
    STokenVo selectById_(@Param("p1") String id);

    @Select(common_select + "AND t.secret_key = #{p1} AND t.status = 1")
    STokenEntity selectBySecretKey(@Param("p1") String secretKey);

    @Select("<script>"
          + "SELECT t.* FROM s_token t WHERE t.deleted = 0 "
          + "AND t.owner_user_id = #{p1.owner_user_id} "
          + "<if test=\"p1.name != null and p1.name != ''\">AND t.name LIKE CONCAT('%', #{p1.name}, '%') </if>"
          + "ORDER BY t.c_time DESC"
          + "</script>")
    IPage<STokenVo> selectPage(Page<STokenVo> page, @Param("p1") STokenVo searchCondition);

    @Update("UPDATE s_token SET used_quota = used_quota + #{delta} WHERE id = #{tokenId}")
    int incrementUsedQuota(@Param("tokenId") String tokenId, @Param("delta") int delta);
}
