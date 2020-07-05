package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfFinanceBudget;
import org.jeecg.modules.finance.entity.TfFinanceDetail;
import org.jeecg.modules.finance.mapper.TfFinanceDetailMapper;
import org.jeecg.modules.finance.mapper.TfFinanceBudgetMapper;
import org.jeecg.modules.finance.service.ITfFinanceBudgetService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: 预算主表
 * @Author: jeecg-boot
 * @Date:   2020-05-26
 * @Version: V1.0
 */
@Service
public class TfFinanceBudgetServiceImpl extends ServiceImpl<TfFinanceBudgetMapper, TfFinanceBudget> implements ITfFinanceBudgetService {

	@Autowired
	private TfFinanceBudgetMapper tfFinanceBudgetMapper;
	@Autowired
	private TfFinanceDetailMapper tfFinanceDetailMapper;
	
	@Override
	@Transactional
	public void saveMain(TfFinanceBudget tfFinanceBudget, List<TfFinanceDetail> tfFinanceDetailList) {
		tfFinanceBudgetMapper.insert(tfFinanceBudget);
		if(tfFinanceDetailList!=null && tfFinanceDetailList.size()>0) {
			for(TfFinanceDetail entity:tfFinanceDetailList) {
				//外键设置
				entity.setTffdBudgetid(tfFinanceBudget.getId());
				tfFinanceDetailMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(TfFinanceBudget tfFinanceBudget,List<TfFinanceDetail> tfFinanceDetailList) {
		tfFinanceBudgetMapper.updateById(tfFinanceBudget);
		
		//1.先删除子表数据
		tfFinanceDetailMapper.deleteByMainId(tfFinanceBudget.getId());
		
		//2.子表数据重新插入
		if(tfFinanceDetailList!=null && tfFinanceDetailList.size()>0) {
			for(TfFinanceDetail entity:tfFinanceDetailList) {
				//外键设置
				entity.setTffdBudgetid(tfFinanceBudget.getId());
				tfFinanceDetailMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		tfFinanceDetailMapper.deleteByMainId(id);
		tfFinanceBudgetMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			tfFinanceDetailMapper.deleteByMainId(id.toString());
			tfFinanceBudgetMapper.deleteById(id);
		}
	}
	
}
