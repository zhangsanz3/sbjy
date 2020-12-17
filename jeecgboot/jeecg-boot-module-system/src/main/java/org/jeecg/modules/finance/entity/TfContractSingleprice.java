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
 * @Description: 单价合同产值
 * @Author: jeecg-boot
 * @Date:   2020-12-17
 * @Version: V1.0
 */
@Data
@TableName("tf_contract_singleprice")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="tf_contract_singleprice对象", description="单价合同产值")
public class TfContractSingleprice implements Serializable {
    private static final long serialVersionUID = 1L;

    /**申请人*/
    @ApiModelProperty(value = "申请人")
    @Excel(name = "创建人", width = 15, dictTable = "sys_user", dicText = "realname", dicCode = "username")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "username")
    private java.lang.String createBy;
    /**主键*/
	@TableId(type = IdType.ID_WORKER_STR)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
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
    private java.lang.String contractnum;
	/**本次累加价格*/
	@Excel(name = "本次累加价格", width = 15)
    @ApiModelProperty(value = "本次累加价格")
    private java.math.BigDecimal tfcsAmount;
	/**流程状态*/
    @Excel(name = "流程状态", width = 15, dicCode = "flowstatus")
    @ApiModelProperty(value = "流程状态")
    @Dict(dicCode = "flowstatus")
    private java.lang.String flowstatus;
	/**流程id*/
	@Excel(name = "流程id", width = 15)
    @ApiModelProperty(value = "流程id")
    private java.lang.String flowid;
	/**流程key*/
	@Excel(name = "流程key", width = 15)
    @ApiModelProperty(value = "流程key")
    private java.lang.String flowkey;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String tfcsRemake;
	/**成本对象*/
	@Excel(name = "成本对象", width = 15, dictTable = "tf_finance_costobject", dicText = "tffc_constname", dicCode = "id")
	@Dict(dictTable = "tf_finance_costobject", dicText = "tffc_constname", dicCode = "id")
    @ApiModelProperty(value = "成本对象")
    private java.lang.String tfcsCostobj;
}
