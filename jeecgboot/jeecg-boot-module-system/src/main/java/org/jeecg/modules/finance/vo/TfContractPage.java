package org.jeecg.modules.finance.vo;

import java.math.BigDecimal;
import java.util.List;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import org.jeecg.modules.finance.entity.TfContract;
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
import org.jeecg.common.aspect.annotation.Dict;

/**
 * @Description: 合同单
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
@Data
@ApiModel(value="tf_contractPage对象", description="合同单")
public class TfContractPage {



    /**主键*/
    @TableId(type = IdType.ID_WORKER_STR)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
    /**创建人*/
    @Excel(name = "创建人", width = 15, dictTable = "sys_user", dicText = "realname", dicCode = "username")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "username")
    @ApiModelProperty(value = "创建人")
    private java.lang.String createBy;
    /**创建日期*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
    /**更新人*/
    @Excel(name = "创建人", width = 15, dictTable = "sys_user", dicText = "realname", dicCode = "username")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "username")
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
    /**更新日期*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
    /**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
    /**合同编号*/
    @Excel(name = "合同编号", width = 15)
    @ApiModelProperty(value = "合同编号")
    private java.lang.String tfcProjectnum;
    /**加急*/
    @Excel(name = "加急", width = 15, dicCode = "emergency_status")
    @Dict(dicCode = "emergency_status")
    @ApiModelProperty(value = "加急")
    private java.lang.String urgent;
    /**合同名称*/
    @Excel(name = "合同名称", width = 15)
    @ApiModelProperty(value = "合同名称")
    private java.lang.String tfcContractname;
    /**合同内容*/
    @Excel(name = "合同内容", width = 15)
    @ApiModelProperty(value = "合同内容")
    private java.lang.String tfcContext;
    /**请示编号*/
    @Excel(name = "请示编号", width = 15)
    @ApiModelProperty(value = "请示编号")
    private java.lang.String tfcApplynum;
    /**公司名称*/
    @Excel(name = "公司名称", width = 15, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @ApiModelProperty(value = "公司名称")
    private java.lang.String tfcCompany;
    /**项目名称*/
    @Excel(name = "项目名称", width = 15, dictTable = "tf_project", dicText = "tfp_name", dicCode = "id")
    @Dict(dictTable = "tf_project", dicText = "tfp_name", dicCode = "id")
    @ApiModelProperty(value = "项目名称")
    private java.lang.String tfcProjectname;
    /**合同分类*/
    @Excel(name = "合同分类", width = 15, dicCode = "contracttype")
    @Dict(dicCode = "contracttype")
    @ApiModelProperty(value = "合同分类")
    private java.lang.String tfcProjectclassify;
    /**计划*/
    @Excel(name = "计划", width = 15, dicCode = "yn")
    @Dict(dicCode = "plan_type")
    @ApiModelProperty(value = "计划")
    private java.lang.String tfaPlan;
    /**乙方单位*/
    @Excel(name = "乙方单位", width = 15, dictTable = "tf_finance_relationship", dicText = "company", dicCode = "id")
    @Dict(dictTable = "tf_finance_relationship", dicText = "company", dicCode = "id")
    @ApiModelProperty(value = "乙方单位")
    private java.lang.String tfcCompanyb;
    /**结算方式*/
    @Excel(name = "结算方式", width = 15, dicCode = "settlementmethod")
    @Dict(dicCode = "settlementmethod")
    @ApiModelProperty(value = "结算方式")
    private java.lang.String tfcSettlement;
    /**发票类型*/
    @Excel(name = "发票类型", width = 15, dicCode = "Invoicetype")
    @Dict(dicCode = "Invoicetype")
    @ApiModelProperty(value = "发票类型")
    private java.lang.String tfcInvoicetype;
    /**税率*/
    @Excel(name = "税率", width = 15, dicCode = "taxrate")
    @Dict(dicCode = "valuetax")
    @ApiModelProperty(value = "税率")
    private java.lang.String tfcTaxes;
    /**付款条件*/
    @Excel(name = "付款条件", width = 15)
    @ApiModelProperty(value = "付款条件")
    private java.lang.String tfcPaymentterms;
    /**金额*/
    @Excel(name = "金额", width = 15)
    @ApiModelProperty(value = "金额")
    private BigDecimal tfcAmount;
    /**备注*/
    @Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String tfcRemake;
    /**合同文本*/
    @Excel(name = "合同文本", width = 15)
    @ApiModelProperty(value = "合同文本")
    @Dict(dictTable = "attachment", dicText = "GROUP_CONCAT(path)", dicCode = "infopath")
    private java.lang.String tfcContracttext;
    /**验收单*/
    @Excel(name = "验收单", width = 15)
    @ApiModelProperty(value = "验收单")
    @Dict(dictTable = "attachment", dicText = "GROUP_CONCAT(path)", dicCode = "infopath")
    private java.lang.String tfcAcceptanceform;
    /**预算清单一*/
    @Excel(name = "预算清单一", width = 15)
    @ApiModelProperty(value = "预算清单一")
    @Dict(dictTable = "attachment", dicText = "GROUP_CONCAT(path)", dicCode = "infopath")
    private java.lang.String tfcBudget1;
    /**预算清单二*/
    @Excel(name = "预算清单二", width = 15)
    @ApiModelProperty(value = "预算清单二")
    @Dict(dictTable = "attachment", dicText = "GROUP_CONCAT(path)", dicCode = "infopath")
    private java.lang.String tfcBudget2;
    /**施工图纸*/
    @Excel(name = "施工图纸", width = 15)
    @ApiModelProperty(value = "施工图纸")
    @Dict(dictTable = "attachment", dicText = "GROUP_CONCAT(path)", dicCode = "infopath")
    private java.lang.String tfcDraw1;
    /**专业深化图纸*/
    @Excel(name = "专业深化图纸", width = 15)
    @ApiModelProperty(value = "专业深化图纸")
    @Dict(dictTable = "attachment", dicText = "GROUP_CONCAT(path)", dicCode = "infopath")
    private java.lang.String tfcDraw2;
    /**流程状态*/
    @Excel(name = "流程状态", width = 15)
    @ApiModelProperty(value = "流程状态")
    @Dict(dicCode = "flowstatus")
    private java.lang.String flowstatus;
    /**流程id*/
    @Excel(name = "流程id", width = 15)
    @ApiModelProperty(value = "流程id")
    private java.lang.String flowid;
    @Excel(name = "流程图", width = 15)
    @ApiModelProperty(value = "流程图")
    private java.lang.String flowkey;
    /**业务类型*/
    @Excel(name = "业务类型", width = 15)
    @ApiModelProperty(value = "业务类型")
    private java.lang.String bsncode;
    /**合同不含税价*/
    @Excel(name = "合同不含税价", width = 15)
    @ApiModelProperty(value = "合同不含税价")
    private BigDecimal tfcUcontractprice;
    /**进项税额*/
    @Excel(name = "进项税额", width = 15)
    @ApiModelProperty(value = "进项税额")
    private BigDecimal tfcAmounttax;
    /**权限*/
    @Excel(name = "权限", width = 15)
    @ApiModelProperty(value = "权限")
    private java.lang.String sys_org_code;
    /**结算金额*/
    @Excel(name = "结算金额", width = 15)
    @ApiModelProperty(value = "结算金额")
    private BigDecimal tfcSettlementamount;
    /**年*/
    @Excel(name = "年", width = 15)
    @ApiModelProperty(value = "年")
    private java.lang.String currentYear;
    /**d导入合同标志*/
    @Excel(name = "导入合同标志", width = 15)
    @ApiModelProperty(value = "导入合同标志")
    private java.lang.String tfcInclude;
	@ExcelCollection(name="成本对象")
	@ApiModelProperty(value = "成本对象")
	private List<TfCostobject> tfCostobjectList;

}
