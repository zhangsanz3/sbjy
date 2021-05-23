package org.jeecg.modules.finance.entity;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.jeecg.common.aspect.annotation.Dict;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 成本对象
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
@ApiModel(value="tf_contract对象", description="合同单")
@Data
@TableName("tf_costobject")
public class TfCostobject implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ID_WORKER_STR)
	@ApiModelProperty(value = "id")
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
	/**成本对象*/
	@Excel(name = "成本对象", width = 15, dictTable = "tf_finance_costobject", dicText = "tffc_constname", dicCode = "id")
	@ApiModelProperty(value = "成本对象")
	@Dict(dictTable = "tf_finance_costobject", dicText = "tffc_constname", dicCode = "tffc_costcode")
	private java.lang.String tfcoName;
	/**预算科目*/
	@Excel(name = "预算科目", width = 15)
	@ApiModelProperty(value = "预算科目")
	private java.lang.String tfcoBudget;
	/**收款方式*/
	@Excel(name = "收款方式", width = 15, dicCode = "paymentmethod")
	@ApiModelProperty(value = "收款方式")
	private java.lang.String tfcoType;
	/**金额*/
	@Excel(name = "金额", width = 15)
	@ApiModelProperty(value = "金额")
	private java.math.BigDecimal tfcoAmount;
	/**核账/扣减金额*/
	@Excel(name = "核账/扣减金额", width = 15)
	@ApiModelProperty(value = "核账/扣减金额")
	private java.math.BigDecimal tfcoAudited;
	/**退还金额*/
	@Excel(name = "退还金额", width = 15)
	@ApiModelProperty(value = "退还金额")
	private java.math.BigDecimal tfcoRamount;
	/**编码*/
	@Excel(name = "编码", width = 15)
	@ApiModelProperty(value = "编码")
	private java.lang.String tfcoCode;
	/**所属公司*/
	@Excel(name = "所属公司", width = 15)
	@ApiModelProperty(value = "所属公司")
	private java.lang.String tfcoComapny;
	/**业务id*/
	@ApiModelProperty(value = "业务id")
	private java.lang.String tfcoInfotypeid;
	/**备注*/
	@Excel(name = "备注", width = 15)
	@ApiModelProperty(value = "备注")
	private java.lang.String tfcoRemake;
	/**业务编码*/
	@Excel(name = "业务编码", width = 15)
	@ApiModelProperty(value = "业务编码")
	@Dict(dicCode = "bsncode")
	private java.lang.String tfcoInfotype;
	/**本月审核产值*/
	@Excel(name = "本月审核产值", width = 15)
	@ApiModelProperty(value = "本月审核产值")
	private java.math.BigDecimal tfcoMpval;
	/**本月上报产值*/
	@Excel(name = "本月上报产值", width = 15)
	@ApiModelProperty(value = "本月上报产值")
	private java.math.BigDecimal tfcoMrepval;
	/**累计审核产值*/
	@Excel(name = "累计审核产值", width = 15)
	@ApiModelProperty(value = "累计审核产值")
	private java.math.BigDecimal tfcoCumulativeval;
	/**累计上报产值*/
	@Excel(name = "累计上报产值", width = 15)
	@ApiModelProperty(value = "累计上报产值")
	private java.math.BigDecimal tfcoRepcumulativeval;
	/**已付金额*/
	@Excel(name = "已付金额", width = 15)
	@ApiModelProperty(value = "已付金额")
	private java.math.BigDecimal tfcoAmountpaid;
	/**未付金额*/
	@Excel(name = "未付金额", width = 15)
	@ApiModelProperty(value = "未付金额")
	private java.math.BigDecimal tfcoUnpaidamount;
	/**权限*/
	@Excel(name = "权限", width = 15)
	@ApiModelProperty(value = "权限")
	private java.lang.String sys_org_code;
	//==================================>产值上报
	@Excel(name = "乙方单位", width = 15)
	@ApiModelProperty(value = "乙方单位")
	private java.lang.String tfcoPartb;
	@Excel(name = "合同编号", width = 15)
	@ApiModelProperty(value = "合同编号")
	private java.lang.String tfcoContractnum;
	@Excel(name = "合同内容", width = 15)
	@ApiModelProperty(value = "合同内容")
	private java.lang.String tfcoContext;
	@Excel(name = "合同含税金额", width = 15)
	@ApiModelProperty(value = "合同含税金额")
	private java.math.BigDecimal tfcoContracttax;
	/**待付款业务id(借款,报销,子表的id(即本表))*/
	@ApiModelProperty(value = "待付款业务id(借款,报销,子表的id(即本表))")
	private java.lang.String tfcoUpayment;
	/**付款时间*/
	@Excel(name = "付款时间", width = 15)
	@ApiModelProperty(value = "付款时间")
	private java.util.Date tfcoPaytime;
}
