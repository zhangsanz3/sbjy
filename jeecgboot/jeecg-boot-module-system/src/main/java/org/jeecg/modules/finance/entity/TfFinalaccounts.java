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
 * @Description: 决算
 * @Author: jeecg-boot
 * @Date:   2021-04-18
 * @Version: V1.0
 */
@Data
@TableName("tf_finalaccounts")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="tf_finalaccounts对象", description="决算")
public class TfFinalaccounts implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ID_WORKER_STR)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**创建人*/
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
	/**公司名称*/
    @Excel(name = "公司名称", width = 30, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @ApiModelProperty(value = "公司名称")
    private java.lang.String company;
	/**项目名称*/
    @Excel(name = "项目名称", width = 15, dictTable = "tf_project", dicText = "tfp_name", dicCode = "id")
    @Dict(dictTable = "tf_project", dicText = "tfp_name", dicCode = "id")
    @ApiModelProperty(value = "项目名称")
    private java.lang.String tffaProject;
	/**预算科目*/
    @Excel(name = "项目名称", width = 15, dictTable = "tf_finance_subject", dicText = "tffs_name", dicCode = "id")
    @Dict(dictTable = "tf_finance_subject", dicText = "tffs_name", dicCode = "id")
    @ApiModelProperty(value = "预算科目")
    private java.lang.String tffaSubject;
    /**年份*/
    @Excel(name = "年份", width = 15)
    @ApiModelProperty(value = "年份")
    private java.lang.Integer tffaYear;
	/**一月*/
	@Excel(name = "一月", width = 15)
    @ApiModelProperty(value = "一月")
    private java.math.BigDecimal tffaJan;
	/**二月*/
	@Excel(name = "二月", width = 15)
    @ApiModelProperty(value = "二月")
    private java.math.BigDecimal tffaFeb;
	/**三月*/
	@Excel(name = "三月", width = 15)
    @ApiModelProperty(value = "三月")
    private java.math.BigDecimal tffaMar;
	/**四月*/
	@Excel(name = "四月", width = 15)
    @ApiModelProperty(value = "四月")
    private java.math.BigDecimal tffaApr;
	/**五月*/
	@Excel(name = "五月", width = 15)
    @ApiModelProperty(value = "五月")
    private java.math.BigDecimal tffaMay;
	/**六月*/
	@Excel(name = "六月", width = 15)
    @ApiModelProperty(value = "六月")
    private java.math.BigDecimal tffaJun;
	/**七月*/
	@Excel(name = "七月", width = 15)
    @ApiModelProperty(value = "七月")
    private java.math.BigDecimal tffaJul;
	/**八月*/
	@Excel(name = "八月", width = 15)
    @ApiModelProperty(value = "八月")
    private java.math.BigDecimal tffaAug;
	/**九月*/
	@Excel(name = "九月", width = 15)
    @ApiModelProperty(value = "九月")
    private java.math.BigDecimal tffaSep;
	/**十月*/
	@Excel(name = "十月", width = 15)
    @ApiModelProperty(value = "十月")
    private java.math.BigDecimal tffaOct;
	/**十一月*/
	@Excel(name = "十一月", width = 15)
    @ApiModelProperty(value = "十一月")
    private java.math.BigDecimal tffaNov;
	/**十二月*/
	@Excel(name = "十二月", width = 15)
    @ApiModelProperty(value = "十二月")
    private java.math.BigDecimal tffaDec;
	/**本年度累计*/
	@Excel(name = "本年度累计", width = 15)
    @ApiModelProperty(value = "本年度累计")
    private java.math.BigDecimal tffaTotal;
}
