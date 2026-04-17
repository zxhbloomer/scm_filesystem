package com.xinyirun.fs.core.mapper.fs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinyirun.fs.bean.entity.fs.SDiskfileEntity;
import com.xinyirun.fs.bean.vo.fs.SDiskfileVo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文件管理 Mapper
 */
@Repository
public interface SDiskfileMapper extends BaseMapper<SDiskfileEntity> {

    String common_select =
        "  SELECT t.* FROM s_diskfile t WHERE true ";

    /** 分页查询（非回收站，支持收藏过滤） */
    @Select("SELECT t.*, (f.file_id IS NOT NULL) AS is_favorite "
        + "  FROM s_diskfile t "
        + "  LEFT JOIN s_file_favorite f ON f.file_id = t.fileid AND f.user_id = #{p1.user_id, jdbcType=VARCHAR} "
        + "  WHERE t.user_id = #{p1.user_id, jdbcType=VARCHAR} "
        + "  AND (t.is_deleted = 0 OR t.is_deleted IS NULL) "
        + "  AND (t.parent_id = #{p1.parent_id, jdbcType=VARCHAR} "
        + "       OR (#{p1.parent_id, jdbcType=VARCHAR} IS NULL AND t.parent_id IS NULL)) "
        + "  AND (t.is_dir = #{p1.is_dir, jdbcType=BOOLEAN} "
        + "       OR #{p1.is_dir, jdbcType=BOOLEAN} IS NULL) "
        + "  AND (#{p1.is_favorite, jdbcType=BOOLEAN} IS NULL "
        + "       OR (#{p1.is_favorite, jdbcType=BOOLEAN} = TRUE AND f.file_id IS NOT NULL) "
        + "       OR (#{p1.is_favorite, jdbcType=BOOLEAN} = FALSE AND f.file_id IS NULL)) "
        + "  ORDER BY t.is_dir DESC, t.upload_date DESC ")
    IPage<SDiskfileVo> selectPage(Page page, @Param("p1") SDiskfileVo searchCondition);

    /** 查询目录列表 */
    @Select(common_select
        + "  AND t.user_id = #{p1, jdbcType=VARCHAR} "
        + "  AND t.is_dir = 1 "
        + "  AND (t.is_deleted = 0 OR t.is_deleted IS NULL) "
        + "  AND (t.parent_id = #{p2, jdbcType=VARCHAR} "
        + "       OR (#{p2, jdbcType=VARCHAR} IS NULL AND t.parent_id IS NULL)) "
        + "  ORDER BY t.display_name ASC ")
    List<SDiskfileVo> selectDirs(@Param("p1") String userId, @Param("p2") String parentId);

    /** 按 fileid 查询单条 */
    @Select(common_select
        + "  AND t.fileid = #{p1, jdbcType=VARCHAR} ")
    SDiskfileVo selectByFileid(@Param("p1") String fileid);

    /** 查询回收站（分页） */
    @Select(common_select
        + "  AND t.user_id = #{p1.user_id, jdbcType=VARCHAR} "
        + "  AND t.is_deleted = 1 "
        + "  ORDER BY t.deleted_time DESC ")
    IPage<SDiskfileVo> selectRecyclePage(Page page, @Param("p1") SDiskfileVo searchCondition);

    /** 清空回收站：直接 DELETE，避免全量加载内存 */
    @Delete("DELETE FROM s_diskfile WHERE user_id = #{p1} AND is_deleted = 1")
    int deleteRecycleByUserId(@Param("p1") String userId);

    /** 首页统计：文件总数 */
    @Select("SELECT COUNT(*) FROM s_diskfile WHERE user_id = #{p1} AND (is_deleted = 0 OR is_deleted IS NULL) AND is_dir = 0")
    Long countFiles(@Param("p1") String userId);

    /** 首页统计：目录总数 */
    @Select("SELECT COUNT(*) FROM s_diskfile WHERE user_id = #{p1} AND (is_deleted = 0 OR is_deleted IS NULL) AND is_dir = 1")
    Long countDirs(@Param("p1") String userId);

    /** 首页统计：已使用存储（字节） */
    @Select("SELECT COALESCE(SUM(file_size), 0) FROM s_diskfile WHERE user_id = #{p1} AND (is_deleted = 0 OR is_deleted IS NULL) AND is_dir = 0")
    Long sumUsedStorage(@Param("p1") String userId);

    /** 最近上传文件（最近10条） */
    @Select(common_select
        + "  AND t.user_id = #{p1, jdbcType=VARCHAR} "
        + "  AND (t.is_deleted = 0 OR t.is_deleted IS NULL) "
        + "  AND t.is_dir = 0 "
        + "  ORDER BY t.upload_date DESC LIMIT 10 ")
    List<SDiskfileVo> selectRecentFiles(@Param("p1") String userId);

    /** 按 fileid 列表查询（用于分享文件列表） */
    @Select("<script>SELECT t.* FROM s_diskfile t WHERE t.fileid IN "
        + "<foreach collection='p1' item='item' open='(' separator=',' close=')'>#{item}</foreach>"
        + " AND (t.is_deleted = 0 OR t.is_deleted IS NULL)"
        + " ORDER BY t.is_dir DESC, t.upload_date DESC</script>")
    List<SDiskfileVo> selectByFileIds(@Param("p1") List<String> fileIds);

    /** 按父目录和 fileid 列表查询（用于分享子目录浏览，只返回分享范围内的文件） */
    @Select("<script>SELECT t.* FROM s_diskfile t WHERE t.parent_id = #{p1} "
        + " AND t.fileid IN <foreach collection='p2' item='item' open='(' separator=',' close=')'>#{item}</foreach>"
        + " AND (t.is_deleted = 0 OR t.is_deleted IS NULL)"
        + " ORDER BY t.is_dir DESC, t.upload_date DESC</script>")
    List<SDiskfileVo> selectByParentIdAndFileIds(@Param("p1") String parentId, @Param("p2") List<String> fileIds);

    /** 查询指定时间范围内上传的文件（用于存储增长时序统计） */
    @Select(common_select
        + "  AND t.user_id = #{p1, jdbcType=VARCHAR} "
        + "  AND (t.is_deleted = 0 OR t.is_deleted IS NULL) "
        + "  AND t.is_dir = 0 "
        + "  AND t.upload_date BETWEEN #{p2} AND #{p3} ")
    List<SDiskfileVo> selectFilesInRange(@Param("p1") String userId,
                                         @Param("p2") LocalDateTime startTime,
                                         @Param("p3") LocalDateTime endTime);
}
