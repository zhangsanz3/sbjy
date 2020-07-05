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
public class FlowLog implements Serializable {
    private static final long serialVersionUID = 1L;

	/**表单名*/
    @ApiModelProperty(value = "表单名")
    @Dict(dicCode = "flowlog")
	@Excel(name = "表单名", width = 15, dicCode = "flowlog")
    private java.lang.String type;
	/**处理人*/
	@Excel(name = "发起人", width = 15, dictTable = "sys_user", dicText = "realname", dicCode = "username")
	@Dict(dictTable = "sys_user", dicText = "realname", dicCode = "username")
    @ApiModelProperty(value = "发起人")
    private java.lang.String userId;
	/**流程编码*/
	@Excel(name = "流程编码", width = 15)
    @ApiModelProperty(value = "流程编码")
    private java.lang.String processInstanceId;
	/**任务描述*/
	@Excel(name = "任务描述", width = 15)
    @ApiModelProperty(value = "任务描述")
    private java.lang.String taskId;
	/**开始时间*/
    @ApiModelProperty(value = "开始时间")
    private java.util.Date time;
	/**状态*/
	@Excel(name = "状态", width = 15, dicCode = "flowlog")
	@Dict(dicCode = "flowlog")
    @ApiModelProperty(value = "状态")
    private java.lang.String message;
	/**标题*/
	@Excel(name = "标题", width = 15)
    @ApiModelProperty(value = "标题")
    private java.lang.String fullMessage;
}
