package org.jeecg.modules.finance.service;

import org.hibernate.annotations.SQLInsert;
import org.jeecg.modules.finance.entity.TfApply;
import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.entity.TfLoan;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 借款
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
public interface ITfLoanService extends IService<TfLoan> {

	/**
	 * 添加一对多
	 * 
	 */
	public void saveMain(TfLoan tfLoan,List<TfCostobject> tfCostobjectList) ;
	
	/**
	 * 修改一对多
	 * 
	 */
	public void updateMain(TfLoan tfLoan,List<TfCostobject> tfCostobjectList);
	
	/**
	 * 删除一对多
	 */
	public void delMain (String id);
	
	/**
	 * 批量删除一对多
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);
	
}
