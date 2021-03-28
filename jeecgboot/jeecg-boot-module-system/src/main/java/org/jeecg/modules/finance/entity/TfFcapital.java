package org.jeecg.modules.finance.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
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
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 资金
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
@Data
@TableName("tf_fcapital")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="tf_fcapital对象", description="资金")
    public class TfFcapital implements Serializable {
    private static final long serialVersionUID = 1L;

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
	/**资金单号*/
	@Excel(name = "资金单号", width = 15)
    @ApiModelProperty(value = "资金单号")
    private java.lang.String tffcNum;
	/**标题*/
	@Excel(name = "标题", width = 15)
    @ApiModelProperty(value = "标题")
    private java.lang.String tffcTitle;
	/**公司名称*/
	@Excel(name = "公司名称", width = 15, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
	@Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @ApiModelProperty(value = "公司名称")
    private java.lang.String tffcCompany;
	/**项目名称*/
	@Excel(name = "项目名称", width = 15, dictTable = "tf_project", dicText = "tfp_name", dicCode = "id")
	@Dict(dictTable = "tf_project", dicText = "tfp_name", dicCode = "id")
    @ApiModelProperty(value = "项目名称")
    private java.lang.String tffcProjectname;
	/**资金类别*/
	@Excel(name = "资金类别", width = 15, dicCode = "fcategory")
	@Dict(dicCode = "fcategory")
    @ApiModelProperty(value = "资金类别")
    private java.lang.String tffcFundCategory;
	/**汇出单位*/
    @ApiModelProperty(value = "汇出单位")
    @Excel(name = "汇出单位", width = 15, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    private java.lang.String tffcRemit;
	/**汇出开户行*/
	@Excel(name = "汇出开户行", width = 15)
    @ApiModelProperty(value = "汇出开户行")
    private java.lang.String tffcRemitbank;
	/**汇出银行账户*/
	@Excel(name = "汇出银行账户", width = 15)
    @ApiModelProperty(value = "汇出银行账户")
    private java.lang.String tffcRemitnum;
	/**汇入单位*/
    @ApiModelProperty(value = "汇入单位")
    @Excel(name = "汇入单位", width = 15, dictTable = "sys_depart", dicText = "dtffsPnameepart_name", dicCode = "id")
    @Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    private java.lang.String tffcRemittance;
	/**汇入开户行*/
	@Excel(name = "汇入开户行", width = 15)
    @ApiModelProperty(value = "汇入开户行")
    private java.lang.String tffcRemittancebank;
	/**汇入银行账户*/
	@Excel(name = "汇入银行账户", width = 15)
    @ApiModelProperty(value = "汇入银行账户")
    private java.lang.String tffcRemittancenum;
	/**金额*/
	@Excel(name = "金额", width = 15)
    @ApiModelProperty(value = "金额")
    private java.math.BigDecimal tffcAmount;
	/**事由*/
	@Excel(name = "事由", width = 15)
    @ApiModelProperty(value = "事由")
    private java.lang.String tffcSubjectmatter;
	/**支付方式*/
	@Excel(name = "支付方式", width = 15, dicCode = "paymethod")
	@Dict(dicCode = "paymethod")
    @ApiModelProperty(value = "支付方式")
    private java.lang.String tffcPaymentmethod;
	/**支付日期*/
	@Excel(name = "支付日期", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "支付日期")
    private java.util.Date tffcPaymentdate;
	/**附件*/
	@Excel(name = "附件", width = 15)
    @ApiModelProperty(value = "附件")
    @Dict(dictTable = "attachment", dicText = "GROUP_CONCAT(path)", dicCode = "infopath")
    private java.lang.String tffcEnclosure;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String tffcRemarks;
	/**流程id*/
	@Excel(name = "流程id", width = 15)
    @ApiModelProperty(value = "流程id")
    private java.lang.String flowid;
	/**流程状态*/
	@Excel(name = "流程状态", width = 15)
    @ApiModelProperty(value = "流程状态")
    @Dict(dicCode = "flowstatus")
    private java.lang.String flowstatus;
    @Excel(name = "流程图", width = 15)
    @ApiModelProperty(value = "流程图")
    private java.lang.String flowkey;
    /**业务类型*/
    @Excel(name = "业务类型", width = 15)
    @ApiModelProperty(value = "业务类型")
    private java.lang.String bsncode;
    /**权限*/
    @Excel(name = "权限", width = 15)
    @ApiModelProperty(value = "权限")
    private java.lang.String sys_org_code;
    /**年*/
    @Excel(name = "年", width = 15)
    @ApiModelProperty(value = "年")
    private java.lang.String currentYear;
}
