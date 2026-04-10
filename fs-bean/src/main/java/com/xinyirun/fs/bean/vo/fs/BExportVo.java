package com.xinyirun.fs.bean.vo.fs;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 文件导出vo
 * </p>
 *
 * @author wwl
 * @since 2021-09-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
public class BExportVo implements Serializable {

    private static final long serialVersionUID = 6285338861779560751L;

    private List<BExportFileItemVo> items;
}
