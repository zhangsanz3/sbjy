package org.jeecg.modules.finance.service;

import org.jeecg.modules.finance.entity.TfTravelTraffic;
import org.jeecg.modules.finance.entity.TfTravelStay;
import org.jeecg.modules.finance.entity.TfTravelTrip;
import org.jeecg.modules.finance.entity.TfTravelCityfee;
import org.jeecg.modules.finance.entity.TfTravelAllowance;
import org.jeecg.modules.finance.entity.TfTravelOther;
import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.entity.TfReimbursement;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 报销
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
public interface ITfReimbursementService extends IService<TfReimbursement> {

	/**
	 * 添加一对多
	 * 
	 */
	public void saveMain(TfReimbursement tfReimbursement,List<TfTravelTraffic> tfTravelTrafficList,List<TfTravelStay> tfTravelStayList,List<TfTravelTrip> tfTravelTripList,List<TfTravelCityfee> tfTravelCityfeeList,List<TfTravelAllowance> tfTravelAllowanceList,List<TfTravelOther> tfTravelOtherList,List<TfCostobject> tfCostobjectList) ;
	
	/**
	 * 修改一对多
	 * 
	 */
	public void updateMain(TfReimbursement tfReimbursement,List<TfTravelTraffic> tfTravelTrafficList,List<TfTravelStay> tfTravelStayList,List<TfTravelTrip> tfTravelTripList,List<TfTravelCityfee> tfTravelCityfeeList,List<TfTravelAllowance> tfTravelAllowanceList,List<TfTravelOther> tfTravelOtherList,List<TfCostobject> tfCostobjectList);
	
	/**
	 * 删除一对多
	 */
	public void delMain (String id);
	
	/**
	 * 批量删除一对多
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);

}
