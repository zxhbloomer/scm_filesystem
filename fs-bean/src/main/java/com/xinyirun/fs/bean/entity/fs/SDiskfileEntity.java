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
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("s_diskfile")
public class SDiskfileEntity implements Serializable {

    private static final long serialVersionUID = 6954834835214513683L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("fileid")
    private String fileid;

    @TableField("appid")
    private Integer appid;

    @TableField("dfs_group_name")
    private String dfs_group_name;

    @TableField("download_num")
    private Integer download_num;

    @TableField("download_pwd")
    private String download_pwd;

    @TableField("expiration_date")
    private LocalDateTime expiration_date;

    @TableField("extra1")
    private String extra1;

    @TableField("extra2")
    private String extra2;

    @TableField("extra3")
    private String extra3;

    @TableField("extra4")
    private String extra4;

    @TableField("extra5")
    private String extra5;

    @TableField("file_ext")
    private String file_ext;

    @TableField("file_flag")
    private String file_flag;

    @TableField("file_name")
    private String file_name;

    @TableField("file_size")
    private BigDecimal file_size;

    @TableField("file_url")
    private String file_url;

    @TableField("filesource")
    private String filesource;

    @TableField("form_id")
    private String form_id;

    @TableField("group_id")
    private String group_id;

    @TableField("group_name")
    private String group_name;

    @TableField("ispublic")
    private String ispublic;

    @TableField("upload_date")
    private LocalDateTime upload_date;

    @TableField("upload_user")
    private String upload_user;

    @TableField("urlalioss")
    private String urlalioss;

    @TableField("urlbfs")
    private String urlbfs;

    @TableField("urlcfs")
    private String urlcfs;

    @TableField("urldisk")
    private String urldisk;

    @TableField("urlfastdfs")
    private String urlfastdfs;

    @TableField("urlmongodb")
    private String urlmongodb;

    @TableField("urlpaxossurlre")
    private String urlpaxossurlre;

    @TableField("urlqiniu")
    private String urlqiniu;

}
