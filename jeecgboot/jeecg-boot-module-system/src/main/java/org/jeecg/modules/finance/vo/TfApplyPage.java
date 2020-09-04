package org.jeecg.modules.finance.vo;

import java.util.List;

import org.jeecg.common.aspect.annotation.Dict;
import org.jeecg.modules.finance.entity.TfApply;
import org.jeecg.modules.finance.entity.TfTravelCityfee;
import org.jeecg.modules.finance.entity.TfTravelOther;
import org.jeecg.modules.finance.entity.TfTravelAllowance;
import org.jeecg.modules.finance.entity.TfTravelStay;
import org.jeecg.modules.finance.entity.TfTravelTraffic;
import org.jeecg.modules.finance.entity.TfTravelTrip;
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
 * @Description: 请示
 * @Author: jeecg-boot
 * @Date:   2020-06-21
 * @Version: V1.0
 */
@Data
@ApiModel(value="tf_applyPage对象", description="请示")
public class TfApplyPage {

	/**主键*/
	@ApiModelProperty(value = "主键")
	private java.lang.String id;
	/**创建人*/
	@ApiModelProperty(value = "创建人")
	@Excel(name = "创建人", width = 15, dictTable = "sys_user", dicText = "realname", dicCode = "username")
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
	@Excel(name = "公司名称", width = 15, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
	@ApiModelProperty(value = "公司名称")
	private java.lang.String company;
	/**项目名称*/
	/**项目名称*/
	@Excel(name = "项目名称", width = 15, dictTable = "tf_project", dicText = "tfp_name", dicCode = "id")
	@ApiModelProperty(value = "项目名称")
	private java.lang.String projectname;
	/**加急*/
	@Excel(name = "是否加急", width = 15, dicCode = "emergency_status")
	@ApiModelProperty(value = "加急")
	private java.lang.String urgent;
	/**申请类型*/
	@Excel(name = "申请类型", width = 15, dictTable = "sys_category", dicText = "name", dicCode = "id")
	@ApiModelProperty(value = "申请类型")
	private java.lang.String tfaApplytype;
	/**采购类型*/
	@Excel(name = "采购类型", width = 15, dicCode = "purchasetype")
	@ApiModelProperty(value = "采购类型")
	private java.lang.String tfaPurchase;
	/**申请内容*/
	@Excel(name = "申请内容", width = 15)
	@ApiModelProperty(value = "申请内容")
	private java.lang.String tfaContext;
	/**签订合同*/
	@Excel(name = "签订合同", width = 15, dicCode = "yn")
	@ApiModelProperty(value = "签订合同")
	private java.lang.String tfaHascontract;
	/**计划*/
	@Excel(name = "计划", width = 15, dicCode = "plan_type")
	@ApiModelProperty(value = "计划")
	private java.lang.String tfaPlan;
	/**金额*/
	@Excel(name = "金额", width = 15)
	@ApiModelProperty(value = "金额")
	private java.math.BigDecimal tfaApplytotal;
	/**是否项目任务*/
	@ApiModelProperty(value = "是否项目任务")
	private java.lang.String tfaIsproject;
	/**备注*/
	@Excel(name = "备注", width = 15)
	@ApiModelProperty(value = "备注")
	private java.lang.String tfaRemarks;
	/**审批状态*/
	@Excel(name = "审批状态",  width = 15, dicCode = "flowstatus")
	@ApiModelProperty(value = "审批状态")
	@Dict(dicCode = "flowstatus")
	private java.lang.String flowstatus;
	/**流程id*/
	@ApiModelProperty(value = "流程id")
	private java.lang.String flowid;
	/**附件*/
	@ApiModelProperty(value = "附件")
	private java.lang.String tfaEnclosure;
	/**采购附件*/
	@ApiModelProperty(value = "采购附件")
	private java.lang.String tfaPurfile;
	/**业务编码*/
	@ApiModelProperty(value = "业务编码")
	private java.lang.String bsncode;
	/**类型*/
	@ApiModelProperty(value = "类型")
	@Dict( dicCode = "applycodetype")
	private java.lang.String tfaCodetype;
	/**年*/
	@Excel(name = "年", width = 15)
	@ApiModelProperty(value = "年")
	private java.lang.String currentYear;

	@ExcelCollection(name="市内交通费")
	@ApiModelProperty(value = "市内交通费")
	private List<TfTravelCityfee> tfTravelCityfeeList;
	@ExcelCollection(name="差旅其他事项")
	@ApiModelProperty(value = "差旅其他事项")
	private List<TfTravelOther> tfTravelOtherList;
	@ExcelCollection(name="出差补贴")
	@ApiModelProperty(value = "出差补贴")
	private List<TfTravelAllowance> tfTravelAllowanceList;
	@ExcelCollection(name="住宿")
	@ApiModelProperty(value = "住宿")
	private List<TfTravelStay> tfTravelStayList;
	@ExcelCollection(name="交通费")
	@ApiModelProperty(value = "交通费")
	private List<TfTravelTraffic> tfTravelTrafficList;
	@ExcelCollection(name="差旅行程")
	@ApiModelProperty(value = "差旅行程")
	private List<TfTravelTrip> tfTravelTripList;
	/**权限*/
	@Excel(name = "经办部门", width = 15, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id,org_type='1'")
	@Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @ApiModelProperty(value = "经办部门")
	private java.lang.String jingban;
	
}
