package org.jeecg.modules.finance.service.impl;

import org.jeecg.modules.finance.entity.TfFinanceReport;
import org.jeecg.modules.finance.entity.TfCostobject;
import org.jeecg.modules.finance.mapper.TfCostobjectMapper;
import org.jeecg.modules.finance.mapper.TfFinanceReportMapper;
import org.jeecg.modules.finance.service.ITfFinanceReportService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: 产值上报
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
@Service
public class TfFinanceReportServiceImpl extends ServiceImpl<TfFinanceReportMapper, TfFinanceReport> implements ITfFinanceReportService {

	@Autowired
	private TfFinanceReportMapper tfFinanceReportMapper;
	@Autowired
	private TfCostobjectMapper tfCostobjectMapper;
	
	@Override
	@Transactional
	public void saveMain(TfFinanceReport tfFinanceReport, List<TfCostobject> tfCostobjectList) {
		tfFinanceReportMapper.insert(tfFinanceReport);
		if(tfCostobjectList!=null && tfCostobjectList.size()>0) {
			for(TfCostobject entity:tfCostobjectList) {
				//外键设置
				entity.setTfcoInfotypeid(tfFinanceReport.getId());
				tfCostobjectMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(TfFinanceReport tfFinanceReport,List<TfCostobject> tfCostobjectList) {
		tfFinanceReportMapper.updateById(tfFinanceReport);
		
		//1.先删除子表数据
		tfCostobjectMapper.deleteByMainId(tfFinanceReport.getId());
		
		//2.子表数据重新插入
		if(tfCostobjectList!=null && tfCostobjectList.size()>0) {
			for(TfCostobject entity:tfCostobjectList) {
				//外键设置
				entity.setTfcoInfotypeid(tfFinanceReport.getId());
				tfCostobjectMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		tfCostobjectMapper.deleteByMainId(id);
		tfFinanceReportMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			tfCostobjectMapper.deleteByMainId(id.toString());
			tfFinanceReportMapper.deleteById(id);
		}
	}
	
}
