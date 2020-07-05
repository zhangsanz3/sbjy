package org.jeecg.modules.finance.vo;

import java.util.List;
import org.jeecg.modules.finance.entity.TfFinanceBudget;
import org.jeecg.modules.finance.entity.TfFinanceDetail;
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
 * @Description: 预算主表
 * @Author: jeecg-boot
 * @Date:   2020-05-26
 * @Version: V1.0
 */
@Data
@ApiModel(value="tf_finance_budgetPage对象", description="预算主表")
public class TfFinanceBudgetPage {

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
	/**总额*/
	@Excel(name = "总额", width = 15)
	@ApiModelProperty(value = "总额")
	private java.math.BigDecimal tffbAmount;
	/**公司*/
	@Excel(name = "公司", width = 15)
	@ApiModelProperty(value = "公司")
	private java.lang.String tffbCompany;
	/**花费*/
	@Excel(name = "花费", width = 15)
	@ApiModelProperty(value = "花费")
	private java.math.BigDecimal tffbSpend;
	/**年份*/
	@Excel(name = "年份", width = 15)
	@ApiModelProperty(value = "年份")
	private java.lang.Integer tffbYear;
	/**名称*/
	@Excel(name = "名称", width = 15)
	@ApiModelProperty(value = "名称")
	private java.lang.String tffbTitle;
	
	@ExcelCollection(name="预算明细")
	@ApiModelProperty(value = "预算明细")
	private List<TfFinanceDetail> tfFinanceDetailList;
	
}
