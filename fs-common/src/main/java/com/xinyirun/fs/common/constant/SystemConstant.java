package com.xinyirun.fs.common.constant;

/**
 * @author zxh
 */
public class SystemConstant {

    private SystemConstant() {
    }

    public static final String REQUEST_METHOD_POST = "POST";

    // 文件存放目录
    public static final String DATA_DIR = "data_dir";
    // 临时目录
    public static final String TEMP_DIR = "temp_dir";
    // 临时目录
    public static final String TEMP_DELETE_MINUTES = "temp_delete_minutes";
    // 临时uri
    public static final String TEMP_URI = "temp_uri";
    // APK目录
    public static final String APK_DIR = "apk_dir";
    // APK目录_OSS
    public static final String APK_DIR_OSS = "apk_dir_oss";
    // APK名称
    public static final String APK_NAME = "apk_name";
    // APK后缀名
    public static final String APK_LAST_NAME = ".apk";
    // 待删除目录
    public static final String DELETE_DIR = "delete_dir";
    // 删除xx天之前待删除目录中的文件
    public static final String DELETE_DAYS = "delete_days";
    // 是否自动删除待删除文件 0-否 1-是
    public static final String AUTO_DELETE = "auto_delete";
    // 导出方式 0 本地服务器 1 oss
    public static final String EXPORT_TYPE = "export_type";

    // excel
    public static final String XLSX_SUFFIX = ".xlsx";
    public static final String XLS_SUFFIX = ".xls";
    public static final String XLSX_CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    /** 图形验证码 session key */
    public static final String SESSION_KEY_IMAGE_CODE = "SESSION_KEY_IMAGE_CODE";
    /** 手机验证码 session key */
    public static final String SESSION_KEY_SMS_CODE = "SESSION_KEY_SMS_CODE";
    /** 用户注册 所保存的密码 */
    public static final String SESSION_KEY_USER_PASSWORD = "SESSION_KEY_USER_PASSWORD";

    // 返回报文头 json格式，编码 utf-8
    public static final String JSON_UTF8 = "application/json;charset=utf-8";
    // 返回 html
    public static final String HTML_UTF8 = "text/html;charset=utf-8";
    // 用户注册 URL
    public static final String FEBS_REGIST_URL = "/user/regist";
    // 权限不足 URL
    public static final String FEBS_ACCESS_DENY_URL = "/access/deny/403";


    /**
     * redis前缀
     */
    public class SESSION_PREFIX {
        public static final String SESSION_USER_PREFIX_PREFIX = "XINYIRUN_FS_USER_SESSION";
    }

    /**
     * 缓存使用常量
     */
    public class CACHE_PC {
        /** 地区级联 */
        public static final String CACHE_AREAS_CASCADER = "CACHE_AREAS_CASCADER";
        /** 字典表 */
        public static final String CACHE_DICT_TYPE = "CACHE_DICT_TYPE";
        /** 列宽 */
        public static final String CACHE_COLUMNS_TYPE = "CACHE_COLUMNS_TYPE";
        /** 系统icon */
        public static final String CACHE_SYSTEM_ICON_TYPE = "CACHE_SYSTEM_ICON_TYPE";
        /** app_key */
        public static final String CACHE_SYSTEM_APP_SECRET_KEY = "CACHE_SYSTEM_APP_SECRET_KEY";
    }

    /**
     * 日志分类
     */
    public class LOG_FLG {
        public static final String OK = "OK";
        public static final String NG = "NG";
    }


    /**
     * 保存附件的方式：本地，oss
     */
    public class STORAGE_TYPE {
        // 本地
        public static final String LOCAL_DISK = "LOCAL_DISK";
        // oss
        public static final String ALI_OSS = "ALI_OSS";
        // none
        public static final String NONE = "NONE";
    }

    /**
     * 文件备份的类型
     */
    public class STORAGE_BACKUP_TYPE {
        // 阿里oss方式备份
        public static final String ALI_OSS_BACKUP_TYPE = "ALI_OSS_BACKUP_TYPE";
    }

    /**
     * redis_lock
     */
    public class REDIS_LOCK {
        public static final String FILE_UPLOAD_KEY = "file_upload_key";
        public static final String WORKING = "working";
        public static final String DONE = "done";
    }
}
