package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfContract;
import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.mapper.TfCostobjectMapper;
import org.jeecg.modules.finance.mapper.TfContractMapper;
import org.jeecg.modules.finance.service.ITfContractService;
import org.jeecg.modules.system.util.Constants;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: 合同单
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
@Service
public class TfContractServiceImpl extends ServiceImpl<TfContractMapper, TfContract> implements ITfContractService {

	@Autowired
	private TfContractMapper tfContractMapper;
	@Autowired
	private TfCostobjectMapper tfCostobjectMapper;
	
	@Override
	@Transactional
	public void saveMain(TfContract tfContract, List<TfCostobject> tfCostobjectList) {
		tfContractMapper.insert(tfContract);
		if(tfCostobjectList!=null && tfCostobjectList.size()>0) {
			for(TfCostobject entity:tfCostobjectList) {
				//外键设置
				entity.setTfcoInfotypeid(tfContract.getId());
				entity.setTfcoInfotype(Constants.CONTRACT);
				tfCostobjectMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(TfContract tfContract,List<TfCostobject> tfCostobjectList) {
		tfContractMapper.updateById(tfContract);
		
		//1.先删除子表数据
		tfCostobjectMapper.deleteByMainId(tfContract.getId());
		
		//2.子表数据重新插入
		if(tfCostobjectList!=null && tfCostobjectList.size()>0) {
			for(TfCostobject entity:tfCostobjectList) {
				//外键设置
				entity.setTfcoInfotypeid(tfContract.getId());
				entity.setTfcoInfotype(Constants.CONTRACT);
				tfCostobjectMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		tfCostobjectMapper.deleteByMainId(id);
		tfContractMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			tfCostobjectMapper.deleteByMainId(id.toString());
			tfContractMapper.deleteById(id);
		}
	}
	
}
