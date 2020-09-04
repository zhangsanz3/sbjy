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
 * @Description: 合同台账
 * @Author: jeecg-boot
 * @Date:   2020-06-15
 * @Version: V1.0
 */
@Data
@TableName("tf_standing_book")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="tf_standing_book对象", description="合同台账")
public class TfStandingBook implements Serializable {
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
	/**合同编号*/
	@Excel(name = "合同编号", width = 15)
    @ApiModelProperty(value = "合同编号")
    private java.lang.String tfsbCnum;
	/**公司名称*/
	@Excel(name = "公司名称", width = 15, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
	@Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @ApiModelProperty(value = "公司名称")
    private java.lang.String tfsbCompany;
	/**项目名称*/
	@Excel(name = "项目名称", width = 15, dictTable = "tf_project", dicText = "tfp_name", dicCode = "id")
	@Dict(dictTable = "tf_project", dicText = "tfp_name", dicCode = "id")
    @ApiModelProperty(value = "项目名称")
    private java.lang.String tfsbPname;
	/**合同名称*/
	@Excel(name = "合同名称", width = 15, dictTable = "tf_contract", dicText = "tfc_contractname", dicCode = "id")
	@Dict(dictTable = "tf_contract", dicText = "tfc_contractname", dicCode = "id")
    @ApiModelProperty(value = "合同名称")
    private java.lang.String tfsbCname;
	/**乙方单位*/
    @ApiModelProperty(value = "乙方单位")
    @Excel(name = "乙方单位", width = 15, dictTable = "tf_finance_relationship", dicText = "company", dicCode = "id")
    @Dict(dictTable = "tf_finance_relationship", dicText = "company", dicCode = "id")
    private java.lang.String tfsbPb;
	/**合同分类*/
	@Excel(name = "合同分类", width = 15, dicCode = "contracttype")
	@Dict(dicCode = "contracttype")
    @ApiModelProperty(value = "合同分类")
    private java.lang.String tfsbCtype;
	/**发票金额*/
//	@Excel(name = "发票金额", width = 15)
//    @ApiModelProperty(value = "发票金额")
    private java.math.BigDecimal tfsbInvoiceamount;
	/**产值*/
	@Excel(name = "产值", width = 15)
    @ApiModelProperty(value = "产值")
    private BigDecimal tfsbOval;
	/**合同内容*/
	@Excel(name = "合同内容", width = 15)
    @ApiModelProperty(value = "合同内容")
    private java.lang.String tfsbContext;
	/**进项税额*/
	@Excel(name = "进项税额", width = 15)
    @ApiModelProperty(value = "进项税额")
    private java.math.BigDecimal tfsbIntax;
	/**已付金额*/
	@Excel(name = "已付金额", width = 15)
    @ApiModelProperty(value = "已付金额")
    private java.math.BigDecimal tfsbAmountpaid;
	/**结算金额*/
	@Excel(name = "结算金额", width = 15)
    @ApiModelProperty(value = "结算金额")
    private java.math.BigDecimal tfsbSamount;
	/**合同不含税价*/
	@Excel(name = "合同不含税价", width = 15)
    @ApiModelProperty(value = "合同不含税价")
    private java.math.BigDecimal tfsbPtax;
	/**合同含税金额*/
	@Excel(name = "合同含税金额", width = 15)
    @ApiModelProperty(value = "合同含税金额")
    private java.math.BigDecimal tfsbCamount;
	/**扣款金额*/
	@Excel(name = "扣款金额", width = 15)
    @ApiModelProperty(value = "扣款金额")
    private java.math.BigDecimal tfsbDamount;
	/**未付金额*/
	@Excel(name = "未付金额", width = 15)
    @ApiModelProperty(value = "未付金额")
    private java.math.BigDecimal tfsbUamount;
	/**付款条件*/
	@Excel(name = "付款条件", width = 15)
    @ApiModelProperty(value = "付款条件")
    private java.lang.String tfsbPayterm;
    /**签订时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "签订时间")
    private java.util.Date tfsbSigningtime;
    /**质保金*/
    @Excel(name = "质保金", width = 15)
    @ApiModelProperty(value = "质保金")
    private java.math.BigDecimal tfsbWarrant ;
    /** 质保金应支付时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "  质保金应支付时间")
    private java.util.Date tfsbWarranttime;
    /** 土地证编号*/
    @Excel(name = "土地证编号", width = 30)
    @ApiModelProperty(value = "土地证编号")
    private java.lang.String tfsbCertificatenum;
    /** 建设工程规划许可证*/
    @Excel(name = "建设工程规划许可证", width = 30)
    @ApiModelProperty(value = "建设工程规划许可证")
    private java.lang.String tfsbConstruction;
	/**成本对象*/
	@Excel(name = "成本对象", width = 15, dictTable = "tf_finance_costobject", dicText = "tffc_constname", dicCode = "tffc_costcode")
	@Dict(dictTable = "tf_finance_costobject", dicText = "tffc_constname", dicCode = "tffc_costcode")
    @ApiModelProperty(value = "成本对象")
    private java.lang.String tfsbObj;
    /**权限*/
    @Excel(name = "权限", width = 15)
    @ApiModelProperty(value = "权限")
    private java.lang.String sys_org_code;
    /**发票含税金额*/
    @Excel(name = "发票含税金额", width = 15)
    @ApiModelProperty(value = "发票含税金额")
    private java.math.BigDecimal tfsbInvoicein;
    /**发票不含税价*/
    @Excel(name = "发票不含税价", width = 15)
    @ApiModelProperty(value = "发票不含税价")
    private java.math.BigDecimal tfsbInvoiceun;
    /**发票进项税*/
    @Excel(name = "发票进项税", width = 15)
    @ApiModelProperty(value = "发票进项税")
    private java.math.BigDecimal tfsbInvoicetax;
    /**印花税率*/
    @Excel(name = "印花税率", width = 15)
    @ApiModelProperty(value = "印花税率")
    private java.lang.String tfsbStamptax;
    /**印花税额*/
    @Excel(name = "印花税额", width = 15)
    @ApiModelProperty(value = "印花税额")
    private java.math.BigDecimal tfsbStampamount;
    /**年*/
    @Excel(name = "年", width = 15)
    @ApiModelProperty(value = "年")
    private java.lang.String currentYear;
}
