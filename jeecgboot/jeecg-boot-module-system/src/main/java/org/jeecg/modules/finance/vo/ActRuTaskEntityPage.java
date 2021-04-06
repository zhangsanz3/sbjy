package org.jeecg.modules.finance.vo;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data
@ApiModel(value="待审任务", description="工作流接口")
public class ActRuTaskEntityPage {

    @ApiModelProperty(value = "主键")
	private String id_;
	@ApiModelProperty(value = "用户手机号")
	private long rev_;
	@ApiModelProperty(value = "用户手机号")
	private String executionId_;//act_ru_execution 的 id
	@ApiModelProperty(value = "用户手机号")
	private String procInstId_;//act_ru_execution 的 id
	@ApiModelProperty(value = "用户手机号")
	private String taskDefId_;
	@ApiModelProperty(value = "用户手机号")
	private String procDefId_;
	@ApiModelProperty(value = "用户手机号")
	private String scopeId_;
	@ApiModelProperty(value = "用户手机号")
	private String subScopeId_;
	@ApiModelProperty(value = "用户手机号")
	private String scopeType_;
	@ApiModelProperty(value = "用户手机号")
	private String scopeDefinitionId_;
	@ApiModelProperty(value = "用户手机号")
	private String name_;//
	@ApiModelProperty(value = "用户手机号")
	private String parentTaskId_;
	@ApiModelProperty(value = "用户手机号")
	private String description_;
	@ApiModelProperty(value = "用户手机号")
	private String taskDefKey_;
	@ApiModelProperty(value = "用户手机号")
	private String owner_;
	@ApiModelProperty(value = "用户手机号")
	private String assignee_;
	@ApiModelProperty(value = "用户手机号")
	private String delegation_;
	@ApiModelProperty(value = "用户手机号")
	private String priority_;
	@ApiModelProperty(value = "用户手机号")
	private String createTime_;
	@ApiModelProperty(value = "用户手机号")
	private Date dueDate_;
	@ApiModelProperty(value = "用户手机号")
	private String category_;
	@ApiModelProperty(value = "用户手机号")
	private long suspensionState_;
	@ApiModelProperty(value = "用户手机号")
	private String tenantId_;
	@ApiModelProperty(value = "用户手机号")
	private String formKey_;
	@ApiModelProperty(value = "用户手机号")
	private Date claimTime_;
	@ApiModelProperty(value = "用户手机号")
	private int isCountEnabled_;
	@ApiModelProperty(value = "用户手机号")
	private long varCount_;
	@ApiModelProperty(value = "用户手机号")
	private long idLinkCount_;
	@ApiModelProperty(value = "用户手机号")
	private long subTaskCount_;

}
