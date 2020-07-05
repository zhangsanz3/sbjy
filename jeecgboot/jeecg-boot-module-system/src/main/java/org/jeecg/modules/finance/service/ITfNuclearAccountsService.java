package org.jeecg.modules.finance.service;

import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.entity.TfNuclearAccounts;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 核账单
 * @Author: jeecg-boot
 * @Date:   2020-06-13
 * @Version: V1.0
 */
public interface ITfNuclearAccountsService extends IService<TfNuclearAccounts> {

	/**
	 * 添加一对多
	 * 
	 */
	public void saveMain(TfNuclearAccounts tfNuclearAccounts,List<TfCostobject> tfCostobjectList) ;
	
	/**
	 * 修改一对多
	 * 
	 */
	public void updateMain(TfNuclearAccounts tfNuclearAccounts,List<TfCostobject> tfCostobjectList);
	
	/**
	 * 删除一对多
	 */
	public void delMain (String id);
	
	/**
	 * 批量删除一对多
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);
	
}
