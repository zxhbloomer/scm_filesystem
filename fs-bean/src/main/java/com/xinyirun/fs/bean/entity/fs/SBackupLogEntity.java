package com.xinyirun.fs.bean.entity.fs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("s_backup_log")
public class SBackupLogEntity implements Serializable {

    private static final long serialVersionUID = -7576434737565448933L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 源文件id
     */
    @TableField("source_file_id")
    private Integer source_file_id;

    /**
     * 源文件url
     */
    @TableField("source_file_url")
    private String source_file_url;

    /**
     * 源文件id
     */
    @TableField("source_file_size")
    private BigDecimal source_file_size;

    /**
     * 新文件id
     */
    @TableField("target_file_id")
    private Integer target_file_id;

    /**
     * 新文件url
     */
    @TableField("target_file_url")
    private String target_file_url;

    /**
     * 新文件id
     */
    @TableField("target_file_size")
    private BigDecimal target_file_size;

    /**
     * 原始磁盘物理地址
     */
    @TableField("original_urldisk")
    private String original_urldisk;

    /**
     * 待删除临时物理地址
     */
    @TableField("del_urldisk")
    private String del_urldisk;

    /**
     * 转移至待删除地址的时间
     */
    @TableField("transfer_time")
    private LocalDateTime transfer_time;


    /**
     * 删除时间
     */
    @TableField("delete_time")
    private LocalDateTime delete_time;


    /**
     * 上传至oss的时间
     */
    @TableField("backup_time")
    private LocalDateTime backup_time;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

}
