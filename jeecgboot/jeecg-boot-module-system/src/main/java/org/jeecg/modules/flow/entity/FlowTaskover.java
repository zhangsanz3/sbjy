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
 * @Description: flow_taskover
 * @Author: jeecg-boot
 * @Date:   2020-05-30
 * @Version: V1.0
 */
@Data
@TableName("flow_taskover")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="flow_taskover对象", description="flow_taskover")
public class FlowTaskover implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ID_WORKER_STR)
    @ApiModelProperty(value = "id")
    private java.lang.String id;
	/**表单名*/
	@Excel(name = "表单名", width = 15)
    @ApiModelProperty(value = "表单名")
    private java.lang.String processFormkey;
	/**处理人*/
	@Excel(name = "发起人", width = 15, dictTable = "sys_user", dicText = "realname", dicCode = "username")
	@Dict(dictTable = "sys_user", dicText = "realname", dicCode = "username")
    @ApiModelProperty(value = "发起人")
    private java.lang.String starter;
	/**权重*/
	@Excel(name = "权重", width = 15)
    @ApiModelProperty(value = "权重")
    private java.lang.String priority;
	/**流程id*/
	@Excel(name = "流程id", width = 15)
    @ApiModelProperty(value = "流程id")
    private java.lang.String processId;
	/**业务码*/
	@Excel(name = "业务码", width = 15, dicCode = "bsncode")
	@Dict(dicCode = "bsncode")
    @ApiModelProperty(value = "业务编码")
    private java.lang.String bsncode;
	/**流程编码*/
	@Excel(name = "流程编码", width = 15)
    @ApiModelProperty(value = "流程编码")
    private java.lang.String processKey;
	/**任务描述*/
	@Excel(name = "任务描述", width = 15)
    @ApiModelProperty(value = "任务描述")
    private java.lang.String taskName;
	/**开始时间*/
	@Excel(name = "开始时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "开始时间")
    private java.util.Date startTime;
	/**状态*/
	@Excel(name = "状态", width = 15, dicCode = "flowresult")
	@Dict(dicCode = "flowresult")
    @ApiModelProperty(value = "状态")
    private java.lang.String type;
	/**完成时间*/
    @ApiModelProperty(value = "完成时间")
    private java.util.Date endTime;
	/**标题*/
	@Excel(name = "标题", width = 15)
    @ApiModelProperty(value = "标题")
    private java.lang.String headline;
	/**标题*/
	@Excel(name = "加急", width = 15, dicCode = "emergency_status")
	@Dict(dicCode = "emergency_status")
	@ApiModelProperty(value = "加急")
	private java.lang.String urgent;
	/**标题*/
	@Excel(name = "处理人", width = 15, dictTable = "sys_user", dicText = "realname", dicCode = "username")
	@Dict(dictTable = "sys_user", dicText = "realname", dicCode = "username")
	@ApiModelProperty(value = "标题")
	private java.lang.String taskAssigin;
}
