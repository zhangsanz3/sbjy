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
 * @Description: 出纳待办
 * @Author: jeecg-boot
 * @Date:   2020-06-21
 * @Version: V1.0
 */
@Data
@TableName("tf_finance_pending")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="tf_finance_pending对象", description="出纳待办")
public class TfFinancePending implements Serializable {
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
	/**标题*/
	@Excel(name = "标题", width = 15)
    @ApiModelProperty(value = "标题")
    private java.lang.String tffpTitle;
	/**编号*/
	@Excel(name = "编号", width = 15)
    @ApiModelProperty(value = "编号")
    private java.lang.String tffpNum;
	/**单据总金额*/
	@Excel(name = "单据总金额", width = 15)
    @ApiModelProperty(value = "单据总金额")
    private java.math.BigDecimal tffpAmount;
	/**类型*/
//	@Excel(name = "类型", width = 15)
    @ApiModelProperty(value = "类型")
    private java.lang.String tffpType;
	/**状态*/
	@Excel(name = "状态", width = 15, replace = {"已完成_1","未完成_0"})
    @ApiModelProperty(value = "状态")
    @Dict(dicCode = "completionstatus")
    private java.lang.String tffpStatus;
	/**处理人*/
	@Excel(name = "处理人", width = 15, dictTable = "sys_user", dicText = "realname", dicCode = "username")
	@Dict(dictTable = "sys_user", dicText = "realname", dicCode = "username")
    @ApiModelProperty(value = "处理人")
    private java.lang.String tffpUser;
	/**公司名称*/
	@Excel(name = "公司名称", width = 15, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
	@Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @ApiModelProperty(value = "公司名称")
    private java.lang.String tffpCompany;
	/**单据类型*/
	@Excel(name = "单据类型", width = 15, dicCode = "bsncode")
    @ApiModelProperty(value = "单据类型")
    @Dict(dicCode = "bsncode")
    private java.lang.String tffpBilltype;
	/**链接*/
//	@Excel(name = "链接", width = 15)
    @ApiModelProperty(value = "链接")
    private java.lang.String tffpUrl;
    /**权限*/
//    @Excel(name = "权限", width = 15)
    @ApiModelProperty(value = "权限")
    private java.lang.String sys_org_code;
    /**业务id*/
//    @Excel(name = "业务id", width = 15)
    @ApiModelProperty(value = "业务id")
    private java.lang.String tffpInfotypeid;
    /**处理时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "处理时间")
    private java.util.Date tffpTodo;
    /**审批完成时间*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "审批完成时间")
    private java.util.Date tffpApprovaletime;

}
