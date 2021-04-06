package org.jeecg.modules.flow.entity;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@Data
@TableName("act_ru_task")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="待审任务", description="工作流接口")
public class ActRuTaskEntity implements Serializable {

    private static final long serialVersionUID = 1L;
	@TableId(value = "id_", type = IdType.INPUT)
    @ApiModelProperty(value = "主键")
	private String id;
	@TableField(value = "rev_")
	@ApiModelProperty(value = "用户手机号")
	private long rev_;
	@TableField(value = "execution_id_")
	@ApiModelProperty(value = "用户手机号")
	private String executionId;//act_ru_execution 的 id
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "proc_inst_id_")
	private String procInstId;//act_ru_execution 的 id
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "task_def_id_")
	private String taskDefId;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "proc_def_id_")
	private String procDefId;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "scope_id_")
	private String scopeId;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "task_def_id_")
	private String subScopeId;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "scope_type_")
	private String scopeType;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "scope_definition_id_")
	private String scopeDefinitionId;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "name_")
	private String name;//
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "parent_task_id_")
	private String parentTaskId;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "description_")
	private String description;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "task_def_key_")
	private String taskDefKey;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "owner_")
	private String owner;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "assignee_")
	private String assignee;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "delegation_")
	private String delegation;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "priority_")
	private String priority;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "create_time_")
	private Date createTime;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "due_date_")
	private Date dueDate;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "category_")
	private String category;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "suspension_state_")
	private long suspensionState;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "tenant_id_")
	private String tenantId;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "form_key_")
	private String formKey;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "claim_time_")
	private Date claimTime;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "is_count_enabled_")
	private int isCountEnabled;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "var_count_")
	private long varCount;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "id_link_count_")
	private long idLinkCount;
	@ApiModelProperty(value = "用户手机号")
	@TableField(value = "sub_task_count_")
	private long subTaskCount;

}
