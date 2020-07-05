package org.jeecg.modules.finance.entity;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.math.BigDecimal;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 差旅行程
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@ApiModel(value="tf_reimbursement对象", description="报销")
@Data
@TableName("tf_travel_trip")
public class TfTravelTrip implements Serializable {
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
	/**开始时间*/
	@Excel(name = "开始日期", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "开始日期")
	private java.util.Date tfttEndtime;
	/**结束日期*/
	@Excel(name = "结束日期", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "结束日期")
	private java.util.Date tfttStarttiem;
	/**出差人*/
	@Excel(name = "出差人", width = 15)
	@ApiModelProperty(value = "出差人")
	private java.lang.String tfttUser;
	/**职位*/
	@Excel(name = "职位", width = 15)
	@ApiModelProperty(value = "职位")
	private java.lang.String tfttPosition;
	/**出发城市*/
	@Excel(name = "出发城市", width = 15)
	@ApiModelProperty(value = "出发城市")
	private java.lang.String tfttStartcity;
	/**到达城市*/
	@Excel(name = "到达城市", width = 15)
	@ApiModelProperty(value = "到达城市")
	private java.lang.String tfttArrivecity;
	/**主表id*/
	@ApiModelProperty(value = "主表id")
	private java.lang.String tfttId;
	/**预算科目*/
	@Excel(name = "预算科目", width = 15)
	@ApiModelProperty(value = "预算科目")
	private java.lang.String tfcoBudget;
	/**报销金额*/
	@Excel(name = "报销金额", width = 15)
	@ApiModelProperty(value = "报销金额")
	private BigDecimal tfttAmount;
	/**预计金额*/
	@Excel(name = "预计金额", width = 15)
	@ApiModelProperty(value = "预计金额")
	private BigDecimal tfttAamount;

}
