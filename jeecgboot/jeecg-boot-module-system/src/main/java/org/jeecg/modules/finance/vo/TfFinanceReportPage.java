package org.jeecg.modules.finance.vo;

import java.util.List;

import org.jeecg.common.aspect.annotation.Dict;
import org.jeecg.modules.finance.entity.TfFinanceReport;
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
 * @Description: 产值上报
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
@Data
@ApiModel(value="tf_finance_reportPage对象", description="产值上报")
public class TfFinanceReportPage {

	/**id*/
	@ApiModelProperty(value = "id")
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
	/**标题*/
	@Excel(name = "标题", width = 15)
	@ApiModelProperty(value = "标题")
	private java.lang.String tffrTitle;
	/**编号*/
	@Excel(name = "编号", width = 15)
	@ApiModelProperty(value = "编号")
	private java.lang.String tffrNum;
	/**合同编号*/
	@Excel(name = "合同编号", width = 15)
	@ApiModelProperty(value = "合同编号")
	private java.lang.String tffrContract;
	/**公司名称*/
	@Excel(name = "公司名称", width = 15)
	@ApiModelProperty(value = "公司名称")
	private java.lang.String company;
	/**项目名称*/
	@Excel(name = "项目名称", width = 15)
	@ApiModelProperty(value = "项目名称")
	private java.lang.String projectname;
	/**乙方单位*/
	@ApiModelProperty(value = "乙方单位")
	@Excel(name = "乙方单位", width = 15, dictTable = "tf_finance_relationship", dicText = "company", dicCode = "id")
	@Dict(dictTable = "tf_finance_relationship", dicText = "company", dicCode = "id")
	private java.lang.String tffrPb;
	/**本月上报产值*/
	@Excel(name = "本月上报产值", width = 15)
	@ApiModelProperty(value = "本月上报产值")
	private java.math.BigDecimal tffrRval;
	/**本月审核产值*/
	@Excel(name = "本月审核产值", width = 15)
	@ApiModelProperty(value = "本月审核产值")
	private java.math.BigDecimal tffrAppval;
	/**支付产值*/
	@Excel(name = "支付产值", width = 15)
	@ApiModelProperty(value = "支付产值")
	private java.math.BigDecimal tffrPayval;
	/**附件*/
	@Excel(name = "附件", width = 15)
	@ApiModelProperty(value = "附件")
	@Dict(dictTable = "attachment", dicText = "GROUP_CONCAT(path)", dicCode = "infopath")
	private java.lang.String tffrEnclosure;
	/**流程id*/
	@Excel(name = "流程id", width = 15)
	@ApiModelProperty(value = "流程id")
	private java.lang.String flowid;
	/**流程状态*/
	@Excel(name = "流程状态", width = 15)
	@ApiModelProperty(value = "流程状态")
	@Dict(dicCode = "flowstatus")
	private java.lang.String flowstatus;
	@Excel(name = "所属年月", width = 15)
	@ApiModelProperty(value = "所属年月")
	private java.lang.String tffrDate;
	/**年*/
	@Excel(name = "年", width = 15)
	@ApiModelProperty(value = "年")
	private java.lang.String currentYear;
	@ExcelCollection(name="成本对象")
	@ApiModelProperty(value = "成本对象")
	private List<TfCostobject> tfCostobjectList;
	
}
