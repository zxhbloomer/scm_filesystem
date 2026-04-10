package com.xinyirun.fs.bean.vo.fs;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(name = "文件管理", description = "文件管理")
@EqualsAndHashCode(callSuper=false)
public class SDiskfileVo implements Serializable {

    private static final long serialVersionUID = -4556161673353080443L;

    private Long id;

    private String fileid;

    private Integer appid;

    private String dfs_group_name;

    private Integer download_num;

    private String download_pwd;

    private LocalDateTime expiration_date;

    private String extra1;

    private String extra2;

    private String extra3;

    private String extra4;

    private String extra5;

    private String file_ext;

    private String file_flag;

    private String file_name;

    private BigDecimal file_size;

    private String file_url;

    private String filesource;

    private String form_id;

    private String group_id;

    private String group_name;

    private String ispublic;

    private LocalDateTime upload_date;

    private String upload_user;

    private String urlalioss;

    private String urlbfs;

    private String urlcfs;

    private String urldisk;

    private String urlfastdfs;

    private String urlmongodb;

    private String urlpaxossurlre;

    private String urlqiniu;

}
