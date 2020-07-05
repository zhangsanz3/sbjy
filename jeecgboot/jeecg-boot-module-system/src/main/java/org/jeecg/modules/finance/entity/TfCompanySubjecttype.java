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
 * @Description: 公司预算科目分类表
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@Data
@TableName("tf_company_subjecttype")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="tf_company_subjecttype对象", description="公司预算科目分类表")
public class TfCompanySubjecttype implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ID_WORKER_STR)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
	/**公司*/
	@Excel(name = "公司", width = 15, dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
	@Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @ApiModelProperty(value = "公司")
    private java.lang.String company;
	/**预算科目*/
	@Excel(name = "预算科目", width = 15,  dicCode = "subjecttype")
	@Dict(dicCode = "subjecttype")
    @ApiModelProperty(value = "预算科目")
    private java.lang.String subjecttype;
    /**权限*/
    @Excel(name = "权限", width = 15)
    @ApiModelProperty(value = "权限")
    private java.lang.String sys_org_code;
}
