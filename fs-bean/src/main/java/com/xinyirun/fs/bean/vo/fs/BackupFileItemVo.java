package com.xinyirun.fs.bean.vo.fs;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 * 文件备份vo
 * </p>
 *
 * @author wwl
 * @since 2022-06-14
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class BackupFileItemVo implements Serializable {

    private static final long serialVersionUID = -2155301513959011191L;

    private Long id;

    private String url;

    private String url_new;

    private String path;

    private String file_name;

    private Long file_size;

}
