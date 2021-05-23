package org.jeecg.modules.finance.service;

import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.entity.TfFinanceContractless;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: tf_finance_contractless
 * @Author: jeecg-boot
 * @Date:   2021-05-16
 * @Version: V1.0
 */
public interface ITfFinanceContractlessService extends IService<TfFinanceContractless> {

	/**
	 * 添加一对多
	 * 
	 */
	public void saveMain(TfFinanceContractless tfFinanceContractless,List<TfCostobject> tfCostobjectList) ;
	
	/**
	 * 修改一对多
	 * 
	 */
	public void updateMain(TfFinanceContractless tfFinanceContractless,List<TfCostobject> tfCostobjectList);
	
	/**
	 * 删除一对多
	 */
	public void delMain (String id);
	
	/**
	 * 批量删除一对多
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);
	
}
