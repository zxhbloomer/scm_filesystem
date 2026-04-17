package com.xinyirun.fs.core.mapper.fs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinyirun.fs.bean.entity.fs.SFileShareAccessRecordEntity;
import com.xinyirun.fs.bean.vo.fs.SFileShareAccessRecordVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SFileShareAccessRecordMapper extends BaseMapper<SFileShareAccessRecordEntity> {

    String common_select =
        "  SELECT t.* FROM s_file_share_access_record t WHERE true ";

    @Select(common_select
        + "  AND t.share_id = #{p1, jdbcType=VARCHAR} ORDER BY t.access_time DESC ")
    List<SFileShareAccessRecordVo> selectByShareId(@Param("p1") String shareId);
}
