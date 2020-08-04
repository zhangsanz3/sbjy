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
 * @Description: 请示
 * @Author: jeecg-boot
 * @Date:   2020-06-04
 * @Version: V1.0
 */
@Data
@TableName("tf_apply")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="tf_apply对象", description="请示")
public class TfApply implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ID_WORKER_STR)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
	@Excel(name = "创建人", width = 15, dictTable = "sys_user", dicText = "realname", dicCode = "username")
	@Dict(dictTable = "sys_user", dicText = "realname", dicCode = "username")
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
    private java.lang.String tfaNum;
	/**申请标题*/
	@Excel(name = "申请标题", width = 15)
    @ApiModelProperty(value = "申请标题")
    private java.lang.String tfaTitle;
	/**公司名称*/
	@Excel(name = "公司名称", width = 15, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id,org_type='1'")
	@Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @ApiModelProperty(value = "公司名称")
    private java.lang.String company;
	/**项目名称*/
	@Excel(name = "项目名称", width = 15, dictTable = "tf_project", dicText = "tfp_name", dicCode = "id")
	@Dict(dictTable = "tf_project", dicText = "tfp_name", dicCode = "id")
    @ApiModelProperty(value = "项目名称")
    private java.lang.String projectname;
	/**加急*/
	@Excel(name = "加急", width = 15, dicCode = "emergency_status")
	@Dict(dicCode = "emergency_status")
    @ApiModelProperty(value = "加急")
    private java.lang.String urgent;
	/**申请类型*/
	@Excel(name = "申请类型", width = 15, dictTable = "sys_category", dicText = "name", dicCode = "id")
	@Dict(dictTable = "sys_category", dicText = "name", dicCode = "id")
    @ApiModelProperty(value = "申请类型")
    private java.lang.String tfaApplytype;
	/**采购类型*/
	@Excel(name = "采购类型", width = 15, dicCode = "purchasetype")
	@Dict(dicCode = "purchasetype")
    @ApiModelProperty(value = "采购类型")
    private java.lang.String tfaPurchase;
	/**申请内容*/
	@Excel(name = "申请内容", width = 15)
    @ApiModelProperty(value = "申请内容")
    private java.lang.String tfaContext;
	/**签订合同*/
	@Excel(name = "签订合同", width = 15, dicCode = "yn")
	@Dict(dicCode = "yn")
    @ApiModelProperty(value = "签订合同")
    private java.lang.String tfaHascontract;
	/**计划*/
	@Excel(name = "计划", width = 15, dicCode = "plan_type")
	@Dict(dicCode = "plan_type")
    @ApiModelProperty(value = "计划")
    private java.lang.String tfaPlan;
	/**金额*/
	@Excel(name = "金额", width = 15)
    @ApiModelProperty(value = "金额")
    private java.math.BigDecimal tfaApplytotal;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String tfaRemarks;
	/**附件*/
	@Excel(name = "附件", width = 15)
    @ApiModelProperty(value = "附件")
	@Dict(dictTable = "attachment", dicText = "GROUP_CONCAT(path)", dicCode = "infopath")
    private java.lang.String tfaEnclosure;
	/**审批状态*/
	@Excel(name = "审批状态", width = 15, dicCode = "flowstatus")
    @ApiModelProperty(value = "审批状态")
	@Dict(dicCode = "flowstatus")
    private java.lang.String flowstatus;
	/**业务类型*/
	@Excel(name = "业务类型", width = 15)
    @ApiModelProperty(value = "业务类型")
    private java.lang.String flowid;
	/**采购附件*/
	@Excel(name = "采购附件", width = 15)
    @ApiModelProperty(value = "采购附件")
	@Dict(dictTable = "attachment", dicText = "GROUP_CONCAT(path)", dicCode = "infopath")
    private java.lang.String tfaPurfile;
	/**是否项目任务*/
	@Excel(name = "是否项目任务", width = 15, dicCode = "yn")
	@Dict(dicCode = "yn")
    @ApiModelProperty(value = "是否项目任务")
    private java.lang.String tfaIsproject;
	/**是否项目任务*/
	@Excel(name = "流程图", width = 15)
	@ApiModelProperty(value = "流程图")
	private java.lang.String flowkey;
	/**业务类型*/
	@Excel(name = "业务类型", width = 15)
	@ApiModelProperty(value = "业务类型")
	private java.lang.String bsncode;
	/**类型*/
	@Excel(name = "类型", width = 15)
	@ApiModelProperty(value = "类型")
	@Dict( dicCode = "applycodetype")
	private java.lang.String tfaCodetype;
	/**权限*/
	@Excel(name = "权限", width = 15)
	@ApiModelProperty(value = "权限")
	private java.lang.String sys_org_code;
	/**权限*/
	@Excel(name = "经办部门", width = 15, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
	@Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @ApiModelProperty(value = "经办部门")
	private java.lang.String jingban;
	
}
