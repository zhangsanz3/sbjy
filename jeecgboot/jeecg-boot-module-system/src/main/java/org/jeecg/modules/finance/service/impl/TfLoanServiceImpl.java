package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfLoan;
import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.mapper.TfCostobjectMapper;
import org.jeecg.modules.finance.mapper.TfLoanMapper;
import org.jeecg.modules.finance.service.ITfLoanService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: 借款
 * @Author: jeecg-boot
 * @Date:   2020-06-11
 * @Version: V1.0
 */
@Service
public class TfLoanServiceImpl extends ServiceImpl<TfLoanMapper, TfLoan> implements ITfLoanService {

	@Autowired
	private TfLoanMapper tfLoanMapper;
	@Autowired
	private TfCostobjectMapper tfCostobjectMapper;
	
	@Override
	@Transactional
	public void saveMain(TfLoan tfLoan, List<TfCostobject> tfCostobjectList) {
		tfLoanMapper.insert(tfLoan);
		if(tfCostobjectList!=null && tfCostobjectList.size()>0) {
			for(TfCostobject entity:tfCostobjectList) {
				//外键设置
				entity.setTfcoInfotypeid(tfLoan.getId());
				tfCostobjectMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(TfLoan tfLoan,List<TfCostobject> tfCostobjectList) {
		tfLoanMapper.updateById(tfLoan);
		
		//1.先删除子表数据
		tfCostobjectMapper.deleteByMainId(tfLoan.getId());
		
		//2.子表数据重新插入
		if(tfCostobjectList!=null && tfCostobjectList.size()>0) {
			for(TfCostobject entity:tfCostobjectList) {
				//外键设置
				entity.setTfcoInfotypeid(tfLoan.getId());
				tfCostobjectMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		tfCostobjectMapper.deleteByMainId(id);
		tfLoanMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			tfCostobjectMapper.deleteByMainId(id.toString());
			tfLoanMapper.deleteById(id);
		}
	}
	
}
