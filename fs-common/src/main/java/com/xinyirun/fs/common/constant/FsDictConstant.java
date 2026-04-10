package com.xinyirun.fs.common.constant;

/**
 * @author zxh
 * @date 2019/9/23
 */
public class FsDictConstant {
    // 字典类型
    /**
     * 删除类型：0：未删除 1：已删除
     */
    public static final String DICT_SYS_DELETE_MAP = "sys_delete_type";
    public static final String DICT_SYS_DELETE_MAP_YES = "1";
    public static final String DICT_SYS_DELETE_MAP_NO = "0";
    public static final String DICT_SYS_DELETE_MAP_ALL = null;

    /**
     * 仓库类型 1（中心仓库）、2（网点仓库）
     */
    public static final String DICT_M_WAREHOUSE_TYPE = "m_warehouse_type";
    public static final String DICT_M_WAREHOUSE_TYPE_ZX = "1";
    public static final String DICT_M_WAREHOUSE_TYPE_WD = "2";

    /**
     * 企业性质（1民营，2国企，3合资，4外资）
     */
    public static final String DICT_M_CUSTOMER_SCOPE = "m_customer_type";
    public static final String DICT_M_CUSTOMER_SCOPE_MY = "1";
    public static final String DICT_M_CUSTOMER_SCOPE_GQ = "2";
    public static final String DICT_M_CUSTOMER_SCOPE_HZ = "3";
    public static final String DICT_M_CUSTOMER_SCOPE_WZ = "4";

    /**
     * 客户来源（1独立开发）
     */
    public static final String DICT_M_CUSTOMER_SOURCE = "m_customer_source";
    public static final String DICT_M_CUSTOMER_SOURCE_DL = "1";

    /**
     * 客户类别：1借款方，2贷款方，3担保方，4管理企业，5其他
     */
    public static final String DICT_M_CUSTOMER_TYPE = "m_customer_type";
    public static final String DICT_M_CUSTOMER_TYPE_JK = "1";
    public static final String DICT_M_CUSTOMER_TYPE_DK = "2";
    public static final String DICT_M_CUSTOMER_TYPE_DB = "3";
    public static final String DICT_M_CUSTOMER_TYPE_GL = "4";
    public static final String DICT_M_CUSTOMER_TYPE_QT = "5";

    /**
     * 企业类型：1有限责任公司（自然人投资或控股），2股份有限公司分公司（上市、国有股份）
     */
    public static final String DICT_M_CUSTOMER_MOLD = "m_customer_mold";
    public static final String DICT_M_CUSTOMER_MOLD_YX = "1";
    public static final String DICT_M_CUSTOMER_MOLD_GF = "2";

    /**
     * 单位：1吨,2湿吨，3卷，4扎，5根
     */
    public static final String DICT_M_UNIT = "m_unit";
    public static final String DICT_M_UNIT_D = "1";
    public static final String DICT_M_UNIT_SD = "2";
    public static final String DICT_M_UNIT_J = "3";
    public static final String DICT_M_UNIT_Z = "4";
    public static final String DICT_M_UNIT_G = "4";

    /**
     * 入库单状态：0制单，1已提交，2审核通过，3审核驳回，4作废
     */
    public static final String DICT_B_IN_STATUS = "b_in_status";
    public static final String DICT_B_IN_STATUS_ZD = "0";
    public static final String DICT_B_IN_STATUS_YTJ = "1";
    public static final String DICT_B_IN_STATUS_TG = "2";
    public static final String DICT_B_IN_STATUS_BH = "3";
    public static final String DICT_B_IN_STATUS_ZF = "4";

    /**
     * 出库计划状态：0制单，1已提交，2审核通过，3审核驳回，4作废
     */
    public static final String DICT_B_OUT_PLAN_STATUS = "b_out_plan_status";
    public static final String DICT_B_OUT_PLAN_STATUS_ZD = "0";
    public static final String DICT_B_OUT_PLAN_STATUS_YTJ = "1";
    public static final String DICT_B_OUT_PLAN_STATUS_TG = "2";
    public static final String DICT_B_OUT_PLAN_STATUS_BH = "3";
    public static final String DICT_B_OUT_PLAN_STATUS_ZF = "4";

    /**
     * 入库单类型：0采购入库，1调拨入库，2退货入库，9监管入库，10普通入库
     */
    public static final String DICT_B_IN_TYPE = "b_in_type";
    public static final String DICT_B_IN_TYPE_CG = "0";
    public static final String DICT_B_IN_TYPE_DB = "1";
    public static final String DICT_B_IN_TYPE_TH = "2";
    public static final String DICT_B_IN_TYPE_JG = "9";
    public static final String DICT_B_IN_TYPE_PT = "10";

    /**
     * 出库计划类型：0调拨出库，1库存调整，2盘亏出库，3监管出库，4普通出库
     */
    public static final String DICT_B_OUT_PLAN_TYPE = "b_out_plan_type";
    public static final String DICT_B_OUT_PLAN_TYPE_DB = "0";
    public static final String DICT_B_OUT_PLAN_TYPE_KC = "1";
    public static final String DICT_B_OUT_PLAN_TYPE_PK = "2";
    public static final String DICT_B_OUT_PLAN_TYPE_JG = "3";
    public static final String DICT_B_OUT_PLAN_TYPE_PT = "4";

    /**
     * 入库单单据类型:0供应链业务 1代理业务 2直销业务 3废钢业务
     */
    public static final String DICT_B_IN_BUSINESS_TYPE = "b_in_bill_type";
    public static final String DICT_B_IN_BUSINESS_TYPE_GYL = "0";
    public static final String DICT_B_IN_BUSINESS_TYPE_DL = "1";
    public static final String DICT_B_IN_BUSINESS_TYPE_ZX = "2";
    public static final String DICT_B_IN_BUSINESS_TYPE_FG = "3";

    /**
     * 出库计划单据类型:0供应链业务 1代理业务 2直销业务 3废钢业务
     */
    public static final String DICT_B_OUT_PLAN_BUSINESS_TYPE = "b_out_plan_bill_type";
    public static final String DICT_B_OUT_PLAN_BUSINESS_TYPE_GYL = "0";
    public static final String DICT_B_OUT_PLAN_BUSINESS_TYPE_DL = "1";
    public static final String DICT_B_OUT_PLAN_BUSINESS_TYPE_ZX = "2";
    public static final String DICT_B_OUT_PLAN_BUSINESS_TYPE_FG = "3";

    /**
     * 操作日志服务
     */
    public static final String DICT_SYS_TABLE_TYPE = "sys_table_type";

    /**
     * 性别：
     */
    public static final String DICT_SYS_SEX_TYPE  = "sys_sex_type";

    /**
     * 在职情况：
     */
    public static final String DICT_USR_SERVICE_TYPE  = "usr_service_type";

    /**
     * 学历情况：
     */
    public static final String DICT_USR_DEGREE_TYPE  = "usr_degree_type";

    /**
     * 婚否：
     */
    public static final String DICT_USR_WED_TYPE  = "usr_wed_type";

}
