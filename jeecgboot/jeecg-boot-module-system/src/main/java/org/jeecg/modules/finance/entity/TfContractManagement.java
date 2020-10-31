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
 * @Description: 合同管理
 * @Author: jeecg-boot
 * @Date:   2020-06-10
 * @Version: V1.0
 */
@Data
@TableName("tf_contract_management")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="tf_contract_management对象", description="合同管理")
public class TfContractManagement implements Serializable {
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
	/**合同编号*/
	@Excel(name = "合同编号", width = 15)
    @ApiModelProperty(value = "合同编号")
    private java.lang.String tfcmNum;
	/**请示编号*/
	@Excel(name = "请示编号", width = 15)
    @ApiModelProperty(value = "请示编号")
    private java.lang.String tfcmApplynum;
	/**合同名称*/
	@Excel(name = "合同名称", width = 15)
    @ApiModelProperty(value = "合同名称")
    private java.lang.String tfcmContractname;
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
	/**乙方单位*/
	@Excel(name = "乙方单位", width = 15, dictTable = "tf_finance_relationship", dicText = "company", dicCode = "id")
	@Dict(dictTable = "tf_finance_relationship", dicText = "company", dicCode = "id")
    @ApiModelProperty(value = "乙方单位")
    private java.lang.String partyB;
	/**合同分类*/
	@Excel(name = "合同分类", width = 15, dicCode = "contracttype")
	@Dict(dicCode = "contracttype")
    @ApiModelProperty(value = "合同分类")
    private java.lang.String tfcmType;
	/**签订时间*/
	@Excel(name = "签订时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "签订时间")
    private java.util.Date tfcmDate;
	/**质保金*/
	@Excel(name = "质保金", width = 15)
    @ApiModelProperty(value = "质保金")
    private java.math.BigDecimal tfcmDeposit;
	/**质保金应支付时间*/
	@Excel(name = "质保金应支付时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "质保金应支付时间")
    private java.util.Date tfcmPaytime;
	/**土地许可证编号*/
	@Excel(name = "土地许可证编号", width = 15)
    @ApiModelProperty(value = "土地许可证编号")
    private java.lang.String tfcmLandnum;
	/**建设工程规划许可证*/
	@Excel(name = "建设工程规划许可证", width = 15)
    @ApiModelProperty(value = "建设工程规划许可证")
    private java.lang.String tfcmCertificate;
	/**印花税率*/
	@Excel(name = "印花税率", width = 15, dicCode = "taxrate")
	@Dict(dicCode = "taxrate")
    @ApiModelProperty(value = "印花税率")
    private java.lang.String tfcmTax;
	/**印花税额*/
	@Excel(name = "印花税额", width = 15)
    @ApiModelProperty(value = "印花税额")
    private java.math.BigDecimal tfcmPtax;
    /**已付金额*/
    @Excel(name = "已付金额", width = 15)
    @ApiModelProperty(value = "已付金额")
    private java.lang.String tfcAlready;
    /**未付金额*/
    @Excel(name = "未付金额", width = 15)
    @ApiModelProperty(value = "未付金额")
    private java.lang.String tfcUnpaid;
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
    /**补充协议合同编号*/
    @Excel(name = "补充协议合同编号", width = 15)
    @ApiModelProperty(value = "补充协议合同编号")
    private String tfcSupplementnum;
    /**是否为补充协议*/
    @Excel(name = "是否为补充协议", width = 15)
    @ApiModelProperty(value = "是否为补充协议")
    private String tfcSupplement;
    /**年*/
    @Excel(name = "年", width = 15)
    @ApiModelProperty(value = "年")
    private java.lang.String currentYear;
    /**请示类型编码*/
    @Excel(name = "请示类型编码", width = 15)
    @ApiModelProperty(value = "请示类型编码")
    private java.lang.String tfcApplycode;
}
