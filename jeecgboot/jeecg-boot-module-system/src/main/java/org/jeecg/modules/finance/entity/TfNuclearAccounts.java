package org.jeecg.modules.finance.entity;

import java.io.Serializable;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 核账单
 * @Author: jeecg-boot
 * @Date:   2020-06-13
 * @Version: V1.0
 */
@ApiModel(value="tf_nuclear_accounts对象", description="核账单")
@Data
@TableName("tf_nuclear_accounts")
public class TfNuclearAccounts implements Serializable {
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
	/**更新人*/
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
	/**编号*/
	@Excel(name = "编号", width = 15)
    @ApiModelProperty(value = "编号")
    private java.lang.String tfnaNum;
	/**标题*/
	@Excel(name = "标题", width = 15)
    @ApiModelProperty(value = "标题")
    private java.lang.String tfnaTitle;
	/**加急*/
	@Excel(name = "加急", width = 15, dicCode = "emergency_status")
    @Dict(dicCode = "emergency_status")
    @ApiModelProperty(value = "加急")
    private java.lang.String urgent;
	/**借款单号*/
	@Excel(name = "借款单号", width = 15)
    @ApiModelProperty(value = "借款单号")
    private java.lang.String tfnaLoannum;
	/**合同编号*/
	@Excel(name = "合同编号", width = 15)
    @ApiModelProperty(value = "合同编号")
    private java.lang.String tfnaContractno;
	/**公司名称*/
	@Excel(name = "公司名称", width = 15, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @ApiModelProperty(value = "公司名称")
    private java.lang.String tfnaCompany;
	/**项目名称*/
	@Excel(name = "项目名称", width = 15, dictTable = "tf_project", dicText = "tfp_name", dicCode = "id")
    @Dict(dictTable = "tf_project", dicText = "tfp_name", dicCode = "id")
    @ApiModelProperty(value = "项目名称")
    private java.lang.String tfnaPname;
	/**借款金额*/
	@Excel(name = "借款金额", width = 15)
    @ApiModelProperty(value = "借款金额")
    private java.math.BigDecimal tfnaLoanamount;
	/**核账金额*/
	@Excel(name = "核账金额", width = 15)
    @ApiModelProperty(value = "核账金额")
    private java.math.BigDecimal tfnaAuditedamount;
	/**退还方式*/
	@Excel(name = "退还方式", width = 15, dicCode = "returnmethod")
    @Dict(dicCode = "returnmethod")
    @ApiModelProperty(value = "退还方式")
    private java.lang.String tfnaReturnmethod;
	/**退还金额*/
	@Excel(name = "退还金额", width = 15)
    @ApiModelProperty(value = "退还金额")
    private java.math.BigDecimal tfnaReturn;
    @Excel(name = "流程图", width = 15)
    @ApiModelProperty(value = "流程图")
    private java.lang.String flowkey;
    /**业务类型*/
    @Excel(name = "业务类型", width = 15)
    @ApiModelProperty(value = "业务类型")
    private java.lang.String bsncode;
    /**流程id*/
    @Excel(name = "流程id", width = 15)
    @ApiModelProperty(value = "流程id")
    private java.lang.String flowid;
    /**流程状态*/
    @Excel(name = "流程状态", width = 15)
    @ApiModelProperty(value = "流程状态")
    @Dict(dicCode = "flowstatus")
    private java.lang.String flowstatus;
    /**权限*/
    @Excel(name = "权限", width = 15)
    @ApiModelProperty(value = "权限")
    private java.lang.String sys_org_code;
    @Excel(name = "经办部门", width = 15, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id,org_type='1'")
	@Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @ApiModelProperty(value = "经办部门")
	private java.lang.String jingban;
    //编码
    @ApiModelProperty(value = "权限条件的查询值")
    private java.lang.String codekey;
    /**年*/
    @Excel(name = "年", width = 15)
    @ApiModelProperty(value = "年")
    private java.lang.String currentYear;
}
