package org.jeecg.modules.finance.vo;

import java.util.List;

import org.jeecg.common.aspect.annotation.Dict;
import org.jeecg.modules.finance.entity.TfReimbursement;
import org.jeecg.modules.finance.entity.TfTravelTraffic;
import org.jeecg.modules.finance.entity.TfTravelStay;
import org.jeecg.modules.finance.entity.TfTravelTrip;
import org.jeecg.modules.finance.entity.TfTravelCityfee;
import org.jeecg.modules.finance.entity.TfTravelAllowance;
import org.jeecg.modules.finance.entity.TfTravelOther;
import org.jeecg.modules.finance.entity.TfCostobject;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.annotation.ExcelEntity;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 报销
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@Data
@ApiModel(value="tf_reimbursementPage对象", description="报销")
public class TfReimbursementPage {

	/**主键*/
	@ApiModelProperty(value = "主键")
	private java.lang.String id;
	/**创建人*/
	@ApiModelProperty(value = "创建人")
	private java.lang.String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "创建日期")
	private java.util.Date createTime;
	/**更新人*/
	@ApiModelProperty(value = "更新人")
	private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "更新日期")
	private java.util.Date updateTime;
	/**所属部门*/
	@ApiModelProperty(value = "所属部门")
	private java.lang.String sysOrgCode;
	/**编号*/
	@Excel(name = "编号", width = 15)
	@ApiModelProperty(value = "编号")
	private java.lang.String tfrNum;
	/**标题*/
	@Excel(name = "标题", width = 15)
	@ApiModelProperty(value = "标题")
	private java.lang.String tfrTitle;
	/**加急*/
	@Excel(name = "加急", width = 15, dicCode = "emergency_status")
	@Dict(dicCode = "emergency_status")
	@ApiModelProperty(value = "加急")
	private java.lang.String urgent;
	/**合同编号*/
	@Excel(name = "合同编号", width = 15)
	@ApiModelProperty(value = "合同编号")
	private java.lang.String tfrContractno;
	/**请示编号*/
	@Excel(name = "请示编号", width = 15)
	@ApiModelProperty(value = "请示编号")
	private java.lang.String tfrApplynum;
	/**公司名称*/
	@Excel(name = "公司名称", width = 15, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
	@Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
	@ApiModelProperty(value = "公司名称")
	private java.lang.String company;
	/**项目名称*/
	@Excel(name = "项目名称", width = 15, dictTable = "tf_project", dicText = "tfp_name", dicCode = "id")
	@Dict(dictTable = "tf_project", dicText = "tfp_name", dicCode = "id")
	@ApiModelProperty(value = "项目名称")
	private java.lang.String projectname;
	/**支付方式*/
	@Excel(name = "支付方式", width = 15, dicCode = "paymethod")
	@Dict(dicCode = "paymethod")
	@ApiModelProperty(value = "支付方式")
	private java.lang.String tfrPaymentmethod;
	/**预计支付日期*/
	@Excel(name = "预计支付日期", width = 15, format = "yyyy-MM-dd ")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
	@DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "预计支付日期")
	private java.util.Date tfrPaymentDate;
	/**计划*/
	@Excel(name = "计划", width = 15, dicCode = "plan_type")
	@Dict(dicCode = "plan_type")
	@ApiModelProperty(value = "计划")
	private java.lang.String tfrPlan;
	/**是否项目任务*/
	@Excel(name = "是否项目任务", width = 15, dicCode = "yn")
	@Dict(dicCode = "yn")
	@ApiModelProperty(value = "是否项目任务")
	private java.lang.String tfrIsproject;
	/**收款单位*/
	@Excel(name = "收款单位", width = 15, dictTable = "tf_finance_relationship", dicText = "company", dicCode = "id")
	@Dict(dictTable = "tf_finance_relationship", dicText = "company", dicCode = "id")
	@ApiModelProperty(value = "收款单位")
	private java.lang.String tfrPayee;
	/**收款人*/
	@Excel(name = "收款人", width = 15, dictTable = "sys_user", dicText = "realname", dicCode = "id")
	@Dict(dictTable = "sys_user", dicText = "realname", dicCode = "id")
	@ApiModelProperty(value = "收款人")
	private java.lang.String tfruser;
	/**银行帐号*/
	@Excel(name = "银行帐号", width = 15, dictTable = "tf_finance_relationshiap", dicText = "tffr_banknum", dicCode = "id")
	@Dict(dictTable = "tf_finance_relationship", dicText = "tffr_banknum", dicCode = "id")
	@ApiModelProperty(value = "银行帐号")
	private java.lang.String tfrBankaccount;
	/**开户行*/
	@Excel(name = "开户行", width = 15, dictTable = "tf_finance_relationship", dicText = "tffr_banks", dicCode = "id")
	@Dict(dictTable = "tf_finance_relationship", dicText = "tffr_banks", dicCode = "id")
	@ApiModelProperty(value = "开户行")
	private java.lang.String tfrOpeningbank;
	/**金额*/
	@Excel(name = "金额", width = 15)
	@ApiModelProperty(value = "金额")
	private java.math.BigDecimal tfrAmount;
	/**事由*/
	@Excel(name = "事由", width = 15)
	@ApiModelProperty(value = "事由")
	private java.lang.String tfrMatter;
	/**其他附件*/
	@Excel(name = "其他附件", width = 15)
	@ApiModelProperty(value = "其他附件")
	@Dict(dictTable = "attachment", dicText = "GROUP_CONCAT(path)", dicCode = "infopath")
	private java.lang.String tfrOaccessories;
	/**退质保单*/
	@Excel(name = "退质保单", width = 15)
	@ApiModelProperty(value = "退质保单")
	@Dict(dictTable = "attachment", dicText = "GROUP_CONCAT(path)", dicCode = "infopath")
	private java.lang.String tfrSurrenderPolicy;
	/**验收单*/
	@Excel(name = "验收单", width = 15)
	@ApiModelProperty(value = "验收单")
	@Dict(dictTable = "attachment", dicText = "GROUP_CONCAT(path)", dicCode = "infopath")
	private java.lang.String tfrAcceptanceform;
	/**流程状态*/
	@Excel(name = "流程状态", width = 15, dicCode = "flowstatus")
	@ApiModelProperty(value = "流程状态")
	@Dict(dicCode = "flowstatus")
	private java.lang.String flowstatus;
	/**流程id*/
	@Excel(name = "流程id", width = 15)
	@ApiModelProperty(value = "流程id")
	private java.lang.String flowid;
	/**备注*/
	@Excel(name = "备注", width = 15)
	@ApiModelProperty(value = "备注")
	private java.lang.String tfrRemarks;
	@Excel(name = "流程图", width = 15)
	@ApiModelProperty(value = "流程图")
	private java.lang.String flowkey;
	/**业务类型*/
	@Excel(name = "业务类型", width = 15)
	@ApiModelProperty(value = "业务类型")
	private java.lang.String bsncode;
	/**差旅报销*/
	@Excel(name = "差旅报销", width = 15)
	@ApiModelProperty(value = "差旅报销")
	private java.lang.String tfrCodetype;
	/**权限*/
	@Excel(name = "权限", width = 15)
	@ApiModelProperty(value = "权限")
	private java.lang.String sys_org_code;
	/**预算类型*/
	@Excel(name = "预算类型", width = 15)
	@ApiModelProperty(value = "预算类型")
	@Dict(dicCode = "budgetny")
	private java.lang.String tfrBudgettype;
	@ExcelCollection(name="差旅行程")
	@ApiModelProperty(value = "差旅行程")
	private List<TfTravelTrip> tfTravelTripList;
	@ExcelCollection(name="交通费")
	@ApiModelProperty(value = "交通费")
	private List<TfTravelTraffic> tfTravelTrafficList;
	@ExcelCollection(name="住宿")
	@ApiModelProperty(value = "住宿")
	private List<TfTravelStay> tfTravelStayList;
	@ExcelCollection(name="市内交通费")
	@ApiModelProperty(value = "市内交通费")
	private List<TfTravelCityfee> tfTravelCityfeeList;
	@ExcelCollection(name="出差补贴")
	@ApiModelProperty(value = "出差补贴")
	private List<TfTravelAllowance> tfTravelAllowanceList;
	@ExcelCollection(name="差旅其他事项")
	@ApiModelProperty(value = "差旅其他事项")
	private List<TfTravelOther> tfTravelOtherList;
	@ExcelCollection(name="预算科目")
	@ApiModelProperty(value = "预算科目")
	private List<TfCostobject> tfCostobjectList;
	@Excel(name = "经办部门", width = 15, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id,org_type='1'")
	@Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @ApiModelProperty(value = "经办部门")
	private java.lang.String jingban;
	/**合同金额*/
	@Excel(name = "合同金额", width = 15)
	@ApiModelProperty(value = "合同金额")
	private java.math.BigDecimal tfrContractamount;
	/**已付金额*/
	@Excel(name = "已付金额", width = 15)
	@ApiModelProperty(value = "已付金额")
	private java.math.BigDecimal tfrAlreadymount;
	/**年*/
	@Excel(name = "年", width = 15)
	@ApiModelProperty(value = "年")
	private java.lang.String currentYear;
	/**决算金额*/
	@Excel(name = "决算金额", width = 15)
	@ApiModelProperty(value = "决算金额")
	private java.math.BigDecimal tfrSettamount;
	/**在途金额*/
	@Excel(name = "在途金额", width = 15)
	@ApiModelProperty(value = "在途金额")
	private java.math.BigDecimal tfrOnetheway;

}
