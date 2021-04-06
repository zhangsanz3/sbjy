package org.jeecg.modules.system.util;

public class Constants {

	/**
	 * (财务)是否是测试状态,禁止作为常量使用
	 */
	public static final boolean IS_TEST = false;
	/**
	 * (财务删除) 是否关闭删除接口
	 */
	public static final boolean DELAPI_CLOSE = true;
	/*
	 * 审批流程状态
	 */
	public static final String FLOWABLE_DRAFT = "0";// 草稿
	public static final String FLOWABLE_RUNNING = "1";// 审核中
	public static final String FLOWABLE_PASS = "2";// 审核通过
	public static final String FLOWABLE_REFUSE = "3";// 驳回
	public static final String FLOWABLE_CALLBACK = "4";// 撤销
	public static final String FLOWABLE_REPULSE = "5";// 打回
	public static final String FLOWABLE_END = "6";// 结束
	public static final String FLOWABLE_DANDIAN = "7";// 单点打回

	public static final String OUTSIDE_THE_PLAN = "outplan";//计划外审批流
	public static final String PLAN_OUT = "0";//计划外审批流状态
	public static final String PLAN_IN = "1";//计划内审批流状态

	public static final String JT_APPROVAL ="group_gl";//集团审批流
	public static final String CASHIER = "1271975828129824769";//出纳职位的id
	public static final String JT_COMPANY_ID = "c6d7cb4deeac411cb3384b1b31278596";//集团id
	public static final String CGZG = "cgzg";//采购主管

	public static final String STATUS_TODO = "0";//未处理

	public static final String STATUS_OK = "1";//已处理

	public static final String PURCHASE_NOTHING = "2";//无
	public static final String PURCHASE_PURCHASE_DEP= "1";//采购部自采
	public static final String PURCHASE_DEP = "1";//部门自采


	public static final String LOAN = "loan";//借款
	public static final String REIMBURSEMENT = "reimbursement";//报销
	public static final String ACCOUNTS = "accounts";//核账
    public static final String VALREPORT = "valreport";//产值上报
	public static final String DEDUCTION = "deduction";//扣款单
    public static final String SETTLEMENT = "settlement";//结算单
	public static final String INCOME = "income";//收入
	public static final String TICKETCOLLECTION = "collection";//收票
	public static final String CAPITAL = "capital";//资金
    public static final String APPLY = "apply";//请示
    public static final String CONTRACT_TYPE_DICT = "hafcontractcode";//半截合同对应的请示类型的编码
    public static final String OTUPLAN_APPROVAL_DICT = "otuplanapprovaldict";//计划外code编码
    public static final String SP = "SP";//收票管理
    public static final String GZSB = "gzsb";//工资社保类型
    public static final String Y = "1";//是
    public static final String N = "0";//否
	public static final String ACPUSH = "acpush";//合同员类型数据字典
    public static final String GCGL = "GC_GL";//工程管理合同
    public static final String BSNCODE = "bsncode";//业务编码字典key
    public static final String CONTRACT = "contract";
    public static final String APPLT_TYPE_CODE = "B03";
	public static final String CONTRACT_RELIEVE = "ctrelieve";//合同解除协议
}
