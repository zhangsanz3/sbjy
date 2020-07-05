package org.jeecg.modules.finance.entity;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 预算明细
 * @Author: jeecg-boot
 * @Date:   2020-05-26
 * @Version: V1.0
 */
@ApiModel(value="tf_finance_budget对象", description="预算主表")
@Data
@TableName("tf_finance_detail")
public class TfFinanceDetail implements Serializable {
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
	/**公司*/
	@Excel(name = "公司", width = 15)
	@ApiModelProperty(value = "公司")
	private java.lang.String tffbCompany;
	/**预算科目编码*/
	@Excel(name = "预算科目编码", width = 15)
	@ApiModelProperty(value = "预算科目编码")
	private java.lang.String tffbCode;
	/**预算科目名称*/
	@Excel(name = "预算科目名称", width = 15)
	@ApiModelProperty(value = "预算科目名称")
	private java.lang.String tffbName;
	/**父id*/
	@Excel(name = "父id", width = 15)
	@ApiModelProperty(value = "父id")
	private java.lang.String tffdFid;
	/**初始金额*/
	@Excel(name = "初始金额", width = 15)
	@ApiModelProperty(value = "初始金额")
	private java.math.BigDecimal tffdInitamount;
	/**花费金额*/
	@Excel(name = "花费金额", width = 15)
	@ApiModelProperty(value = "花费金额")
	private java.math.BigDecimal tffdSpendamount;
	/**预算年份*/
	@Excel(name = "预算年份", width = 15)
	@ApiModelProperty(value = "预算年份")
	private java.lang.Integer tffdYear;
	/**所属季度*/
	@Excel(name = "所属季度", width = 15)
	@ApiModelProperty(value = "所属季度")
	private java.lang.String tffdQuarter;
	/**预算主表*/
	@ApiModelProperty(value = "预算主表")
	private java.lang.String tffdBudgetid;
	/**权限*/
	@Excel(name = "权限", width = 15)
	@ApiModelProperty(value = "权限")
	private java.lang.String sys_org_code;
}
