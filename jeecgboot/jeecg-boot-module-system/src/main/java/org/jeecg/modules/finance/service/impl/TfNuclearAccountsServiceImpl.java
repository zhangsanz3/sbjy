package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfNuclearAccounts;
import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.mapper.TfCostobjectMapper;
import org.jeecg.modules.finance.mapper.TfNuclearAccountsMapper;
import org.jeecg.modules.finance.service.ITfNuclearAccountsService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: 核账单
 * @Author: jeecg-boot
 * @Date:   2020-06-13
 * @Version: V1.0
 */
@Service
public class TfNuclearAccountsServiceImpl extends ServiceImpl<TfNuclearAccountsMapper, TfNuclearAccounts> implements ITfNuclearAccountsService {

	@Autowired
	private TfNuclearAccountsMapper tfNuclearAccountsMapper;
	@Autowired
	private TfCostobjectMapper tfCostobjectMapper;
	
	@Override
	@Transactional
	public void saveMain(TfNuclearAccounts tfNuclearAccounts, List<TfCostobject> tfCostobjectList) {
		tfNuclearAccountsMapper.insert(tfNuclearAccounts);
		if(tfCostobjectList!=null && tfCostobjectList.size()>0) {
			for(TfCostobject entity:tfCostobjectList) {
				//外键设置
				entity.setTfcoInfotypeid(tfNuclearAccounts.getId());
				entity.setId(null);
				tfCostobjectMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(TfNuclearAccounts tfNuclearAccounts,List<TfCostobject> tfCostobjectList) {
		tfNuclearAccountsMapper.updateById(tfNuclearAccounts);
		
		//1.先删除子表数据
		tfCostobjectMapper.deleteByMainId(tfNuclearAccounts.getId());
		
		//2.子表数据重新插入
		if(tfCostobjectList!=null && tfCostobjectList.size()>0) {
			for(TfCostobject entity:tfCostobjectList) {
				//外键设置
				entity.setTfcoInfotypeid(tfNuclearAccounts.getId());
				tfCostobjectMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		tfCostobjectMapper.deleteByMainId(id);
		tfNuclearAccountsMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			tfCostobjectMapper.deleteByMainId(id.toString());
			tfNuclearAccountsMapper.deleteById(id);
		}
	}
	
}
