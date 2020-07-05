package org.jeecg.modules.finance.entity;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import java.util.Date;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 住宿
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@ApiModel(value="tf_reimbursement对象", description="报销")
@Data
@TableName("tf_travel_stay")
public class TfTravelStay implements Serializable {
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
	/**开始日期*/
	@Excel(name = "开始日期", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "开始日期")
	private java.util.Date tftsStime;
	/**结束日期*/
	@Excel(name = "结束日期", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "结束日期")
	private java.util.Date tftsEtime;
	/**出差人*/
	@Excel(name = "出差人", width = 15)
	@ApiModelProperty(value = "出差人")
	private java.lang.String tftsUser;
	/**职位*/
	@Excel(name = "职位", width = 15)
	@ApiModelProperty(value = "职位")
	private java.lang.String tftsRole;
	/**城市*/
	@Excel(name = "城市", width = 15)
	@ApiModelProperty(value = "城市")
	private java.lang.String tftsCity;
	/**天数*/
	@Excel(name = "天数", width = 15)
	@ApiModelProperty(value = "天数")
	private java.lang.Integer tftsNight;
	/**单价*/
	@Excel(name = "单价", width = 15)
	@ApiModelProperty(value = "单价")
	private java.lang.String tftsPrice;
	/**主表ID*/
	@ApiModelProperty(value = "主表ID")
	private java.lang.String tftsRid;
}
