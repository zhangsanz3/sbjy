package org.jeecg.modules.flow.entity;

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
 * @Description: flow_task
 * @Author: jeecg-boot
 * @Date:   2020-05-30
 * @Version: V1.0
 */
@Data
@TableName("flow_task")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="flow_task对象", description="flow_task")
public class FlowTask implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ID_WORKER_STR)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**任务id*/
	@Excel(name = "任务id", width = 15)
    @ApiModelProperty(value = "任务id")
    private java.lang.String taskKey;
	/**流程id*/
	@Excel(name = "流程id", width = 15)
    @ApiModelProperty(value = "流程id")
    private java.lang.String processId;
	/**业务码*/
	@Excel(name = "业务码", width = 15, dicCode = "bsncode")
	@Dict(dicCode = "bsncode")
    @ApiModelProperty(value = "业务码")
    private java.lang.String bsncode;
	/**处理人*/
	@Excel(name = "处理人", width = 15, dictTable = "sys_user", dicText = "realname", dicCode = "username")
	@Dict(dictTable = "sys_user", dicText = "realname", dicCode = "username")
    @ApiModelProperty(value = "处理人")
    private java.lang.String taskAssigin;
	/**任务描述*/
	@Excel(name = "任务描述", width = 15)
    @ApiModelProperty(value = "任务描述")
    private java.lang.String taskName;
	/**开始时间*/
	@Excel(name = "开始时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "开始时间")
    private java.util.Date startTime;
	/**状态*/
	@Excel(name = "状态", width = 15, dicCode = "flowstatus")
	@Dict(dicCode = "flowstatus")
    @ApiModelProperty(value = "状态")
    private java.lang.String state;
	/**标题*/
	@Excel(name = "标题", width = 15)
    @ApiModelProperty(value = "标题")
    private java.lang.String headline;
	/**发起人*/
	@Excel(name = "发起人", width = 15, dictTable = "sys_user", dicText = "realname", dicCode = "username")
	@Dict(dictTable = "sys_user", dicText = "realname", dicCode = "username")
    @ApiModelProperty(value = "发起人")
    private java.lang.String starter;
	/**pk*/
	@Excel(name = "pk", width = 15)
    @ApiModelProperty(value = "pk")
    private java.lang.String processFormkey;
	/**pk*/
	@Excel(name = "发起人", width = 15, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
	@Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
	private java.lang.String company;
	/**标题*/
	@Excel(name = "加急", width = 15, dicCode = "emergency_status")
	@Dict(dicCode = "emergency_status")
	@ApiModelProperty(value = "加急")
	private java.lang.String urgent;
	/**标题*/
	@ApiModelProperty(value = "flowkey")
	private java.lang.String processKey;
	/**标题*/
	@ApiModelProperty(value = "money")
	private java.math.BigDecimal money;
}
