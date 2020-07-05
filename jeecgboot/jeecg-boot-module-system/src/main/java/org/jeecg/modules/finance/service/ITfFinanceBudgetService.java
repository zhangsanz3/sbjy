package org.jeecg.modules.finance.service;

import org.jeecg.modules.finance.entity.TfFinanceDetail;
import org.jeecg.modules.finance.entity.TfFinanceBudget;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 预算主表
 * @Author: jeecg-boot
 * @Date:   2020-05-26
 * @Version: V1.0
 */
public interface ITfFinanceBudgetService extends IService<TfFinanceBudget> {

	/**
	 * 添加一对多
	 * 
	 */
	public void saveMain(TfFinanceBudget tfFinanceBudget,List<TfFinanceDetail> tfFinanceDetailList) ;
	
	/**
	 * 修改一对多
	 * 
	 */
	public void updateMain(TfFinanceBudget tfFinanceBudget,List<TfFinanceDetail> tfFinanceDetailList);
	
	/**
	 * 删除一对多
	 */
	public void delMain (String id);
	
	/**
	 * 批量删除一对多
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);
	
}
