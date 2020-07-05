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
 * @Description: 工作流接口
 * @Author: jeecg-boot
 * @Date:   2020-05-19
 * @Version: V1.0
 */
@Data
@TableName("flow_interface")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="flow_interface对象", description="工作流接口")
public class FlowInterface implements Serializable {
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
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**接口名*/
	@Excel(name = "接口名", width = 15)
    @ApiModelProperty(value = "接口名")
    private java.lang.String processKey;
	/**接口描述*/
	@Excel(name = "接口描述", width = 15)
    @ApiModelProperty(value = "接口描述")
    private java.lang.String keyDescribe;
	/**接口类型*/
	@Excel(name = "接口类型", width = 15)
    @ApiModelProperty(value = "接口类型")
    private java.lang.String keyType;
	/**业务编码*/
	@Excel(name = "业务编码", width = 15)
    @ApiModelProperty(value = "业务编码")
    private java.lang.String bsnCode;
	/**接口请求地址*/
	@Excel(name = "接口请求地址", width = 15)
    @ApiModelProperty(value = "接口请求地址")
    private java.lang.String url;
	/**审核展示界面*/
	@Excel(name = "审核展示界面", width = 15)
    @ApiModelProperty(value = "审核展示界面")
    private java.lang.String confirmPage;
	/**启动类*/
	@Excel(name = "启动类", width = 15)
    @ApiModelProperty(value = "启动类")
    private java.lang.String startingClass;
	/**启动方法*/
	@Excel(name = "启动方法", width = 15)
    @ApiModelProperty(value = "启动方法")
    private java.lang.String startingMethod;
	/**组装processformkey使用*/
	@Excel(name = "组装processformkey使用", width = 15)
    @ApiModelProperty(value = "组装processformkey使用")
    private java.lang.String processEntity;
	/**get/post*/
	@Excel(name = "get/post", width = 15)
    @ApiModelProperty(value = "get/post")
    private java.lang.String method;
}
