package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfFinanceContractless;
import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.mapper.TfCostobjectMapper;
import org.jeecg.modules.finance.mapper.TfFinanceContractlessMapper;
import org.jeecg.modules.finance.service.ITfFinanceContractlessService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: tf_finance_contractless
 * @Author: jeecg-boot
 * @Date:   2021-05-16
 * @Version: V1.0
 */
@Service
public class TfFinanceContractlessServiceImpl extends ServiceImpl<TfFinanceContractlessMapper, TfFinanceContractless> implements ITfFinanceContractlessService {

	@Autowired
	private TfFinanceContractlessMapper tfFinanceContractlessMapper;
	@Autowired
	private TfCostobjectMapper tfCostobjectMapper;
	
	@Override
	@Transactional
	public void saveMain(TfFinanceContractless tfFinanceContractless, List<TfCostobject> tfCostobjectList) {
		tfFinanceContractlessMapper.insert(tfFinanceContractless);
		if(tfCostobjectList!=null && tfCostobjectList.size()>0) {
			for(TfCostobject entity:tfCostobjectList) {
				//外键设置
				entity.setTfcoInfotypeid(tfFinanceContractless.getId());
				tfCostobjectMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(TfFinanceContractless tfFinanceContractless,List<TfCostobject> tfCostobjectList) {
		tfFinanceContractlessMapper.updateById(tfFinanceContractless);
		
		//1.先删除子表数据
		tfCostobjectMapper.deleteByMainId(tfFinanceContractless.getId());
		
		//2.子表数据重新插入
		if(tfCostobjectList!=null && tfCostobjectList.size()>0) {
			for(TfCostobject entity:tfCostobjectList) {
				//外键设置
				entity.setTfcoInfotypeid(tfFinanceContractless.getId());
				tfCostobjectMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		tfCostobjectMapper.deleteByMainId(id);
		tfFinanceContractlessMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			tfCostobjectMapper.deleteByMainId(id.toString());
			tfFinanceContractlessMapper.deleteById(id);
		}
	}
	
}
