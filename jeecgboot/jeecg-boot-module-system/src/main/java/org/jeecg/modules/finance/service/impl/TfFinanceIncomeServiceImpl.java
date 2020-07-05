package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfFinanceIncome;
import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.mapper.TfCostobjectMapper;
import org.jeecg.modules.finance.mapper.TfFinanceIncomeMapper;
import org.jeecg.modules.finance.service.ITfFinanceIncomeService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: 收入
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
@Service
public class TfFinanceIncomeServiceImpl extends ServiceImpl<TfFinanceIncomeMapper, TfFinanceIncome> implements ITfFinanceIncomeService {

	@Autowired
	private TfFinanceIncomeMapper tfFinanceIncomeMapper;
	@Autowired
	private TfCostobjectMapper tfCostobjectMapper;
	
	@Override
	@Transactional
	public void saveMain(TfFinanceIncome tfFinanceIncome, List<TfCostobject> tfCostobjectList) {
		tfFinanceIncomeMapper.insert(tfFinanceIncome);
		if(tfCostobjectList!=null && tfCostobjectList.size()>0) {
			for(TfCostobject entity:tfCostobjectList) {
				//外键设置
				entity.setTfcoInfotypeid(tfFinanceIncome.getId());
				tfCostobjectMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(TfFinanceIncome tfFinanceIncome,List<TfCostobject> tfCostobjectList) {
		tfFinanceIncomeMapper.updateById(tfFinanceIncome);
		
		//1.先删除子表数据
		tfCostobjectMapper.deleteByMainId(tfFinanceIncome.getId());
		
		//2.子表数据重新插入
		if(tfCostobjectList!=null && tfCostobjectList.size()>0) {
			for(TfCostobject entity:tfCostobjectList) {
				//外键设置
				entity.setTfcoInfotypeid(tfFinanceIncome.getId());
				tfCostobjectMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		tfCostobjectMapper.deleteByMainId(id);
		tfFinanceIncomeMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			tfCostobjectMapper.deleteByMainId(id.toString());
			tfFinanceIncomeMapper.deleteById(id);
		}
	}
	
}
